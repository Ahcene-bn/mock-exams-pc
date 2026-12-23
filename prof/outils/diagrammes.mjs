import {JSDOM} from 'jsdom'; import fs from 'fs';
const dom=new JSDOM('<body></body>'); globalThis.window=dom.window; globalThis.document=dom.window.document;
const mermaid=(await import('mermaid')).default;
const base=process.argv[2];
for(const n of process.argv.slice(3)){const t=fs.readFileSync(`${base}/examens/examen-${n}/réponse.md`,'utf8');
 let i=0; for(const m of t.matchAll(/```mermaid\n([\s\S]*?)```/g)){i++; try{await mermaid.parse(m[1]);console.log(n,i,'ok')}catch(e){console.log(n,i,'KO',String(e.message).slice(0,300))}}}
process.exit(0)
