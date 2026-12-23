"""Applique les corrigés dans une copie du dépôt, puis lance les tests et les Main.
Usage (racine du dépôt) : python prof/outils/corriges.py <dossier de copie, effacé s'il existe> <n° d'examen>..."""
import glob,io,os,re,shutil,subprocess,sys
dst=sys.argv[1]; nums=sys.argv[2:]
if os.path.exists(dst): shutil.rmtree(dst)
os.makedirs(dst)
def rd(p): return io.open(p,encoding='utf-8').read()
def appliquer(base,corr):
    pom=re.sub(r'<modules>.*?</modules>','<modules>'+''.join(f'<module>examens/examen-{n}</module>' for n in nums)+'</modules>',rd('pom.xml'),flags=re.S)
    os.makedirs(base); io.open(f'{base}/pom.xml','w',encoding='utf-8').write(pom)
    for n in nums:
        d=f'{base}/examens/examen-{n}'; shutil.copytree(f'examens/examen-{n}',d,ignore=shutil.ignore_patterns('target'))
        if not corr: continue
        t=rd(f'{d}/réponse.md')
        for l in re.findall(r'^Fichiers? à supprimer.*',t,re.M):
            for f in re.findall(r'`([^`]+)`',l): s,q=f.split('/',1); os.remove(f'{d}/{s}/src/main/kotlin/{q}')
        nb=0
        for kind,f,body in re.findall(r'```kotlin\n// (fichier|test) : (\S+)\n(.*?)```',t,re.S):
            s,q=f.split('/',1); p=f"{d}/{s}/src/{'main' if kind=='fichier' else 'test'}/kotlin/{q}"
            os.makedirs(os.path.dirname(p),exist_ok=True); io.open(p,'w',encoding='utf-8',newline='\n').write(body); nb+=1
        print('examen',n,':',nb,'fichiers de corrigé')
appliquer(f'{dst}/depart',False); appliquer(f'{dst}/corrige',True)
# un seul Maven pour les deux versions : les modules de départ sont renommés pour rester uniques
for f in glob.glob(f'{dst}/depart/**/pom.xml',recursive=True):
    x=rd(f).replace('<artifactId>examen-','<artifactId>depart-').replace('<artifactId>mock-exams-pc','<artifactId>depart-racine')
    io.open(f,'w',encoding='utf-8').write(x)
io.open(f'{dst}/pom.xml','w',encoding='utf-8').write('<project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion><groupId>v</groupId><artifactId>v</artifactId><version>1</version><packaging>pom</packaging><modules><module>depart</module><module>corrige</module></modules></project>')
r=subprocess.run(f'mvn -q -B -T {min(6,os.cpu_count() or 2)} test -Dmaven.test.failure.ignore=true',shell=True,cwd=dst,stdout=open(f'{dst}/mvn.log','w'),stderr=subprocess.STDOUT).returncode
err=[l.strip() for l in io.open(f'{dst}/mvn.log',encoding='utf-8',errors='replace') if re.search(r'\.kt:|<<< |BUILD FAIL|expected:|Exception:|ERROR',l) and 'WARN' not in l]
print('== maven code',r); print('\n'.join(x[-260:] for x in err[:30]))
for f in sorted(glob.glob(f'{dst}/corrige/examens/*/*/target/surefire-reports/*.txt')):
    f=f.replace('\\','/'); print('/'.join(f.split('/')[-5:-3]),f.split('/')[-1][:-4],re.search(r'Tests run.*?Err\w+: \d+',rd(f))[0])
jar=glob.glob(os.path.expanduser('~/.m2/repository/org/jetbrains/kotlin/kotlin-stdlib/2.4.21/kotlin-stdlib-2.4.21.jar'))[0]
R=[]
for v in ('depart','corrige'):
    for m in sorted(glob.glob(f'{dst}/{v}/examens/*/situation-*')):
        c=re.search(r'<mainClass>(.*?)<',rd(m+'/pom.xml'))[1]
        R.append((v,m.replace('\\','/').split('/')[-2:],subprocess.Popen(['java','-Dstdout.encoding=UTF-8','-Dstderr.encoding=UTF-8','-cp',m+'/target/classes'+os.pathsep+jar,c],stdout=subprocess.PIPE,stderr=subprocess.STDOUT)))
        if len(R)%4==0: [r[2].wait() for r in R if r[2].stdout is None]
for v,m,p in R:
    o=p.communicate(timeout=60)[0].decode('utf-8','replace').strip().split('\n'); print(f'--- {v} {"/".join(m)} (code {p.returncode})'); print('\n'.join('   '+x[:150] for x in o[:16]))
