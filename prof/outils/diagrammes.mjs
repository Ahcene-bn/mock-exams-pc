import {JSDOM} from 'jsdom'; import fs from 'fs';
const dom=new JSDOM('<body></body>'); globalThis.window=dom.window; globalThis.document=dom.window.document;
const mermaid=(await import('mermaid')).default;
const base=process.argv[2];
for(const n of [1,2,3,4,5,6]){const t=fs.readFileSync(`${base}/examens/examen-0${n}/réponse.md`,'utf8');
 let i=0; for(const m of t.matchAll(/```mermaid\n([\s\S]*?)```/g)){i++; try{await mermaid.parse(m[1]);console.log(n,i,'ok')}catch(e){console.log(n,i,'KO',String(e.message).slice(0,300))}}}
process.exit(0)
