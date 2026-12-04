// Converts the adult pathology data files (data-src/<System>.js, `const pathoData = [...]`) to JSON
// in data-src/json/. Run once from tools/:  node convert_js.js
const fs = require('fs'), vm = require('vm'), path = require('path');
const src = path.join(__dirname, '..', 'data-src');
fs.mkdirSync(path.join(src, 'json'), { recursive: true });
for (const f of ['Cardio','CNS','Endo','Female','General','GIT','Heme','Immune','Male','MSK','Renal','Respa','Skin']) {
  const code = fs.readFileSync(path.join(src, f + '.js'), 'utf8');
  const ctx = {}; vm.createContext(ctx);
  const arr = vm.runInContext(code + '\n;pathoData', ctx);
  fs.writeFileSync(path.join(src, 'json', f + '.json'), JSON.stringify(arr));
  console.log(f, arr.length);
}
