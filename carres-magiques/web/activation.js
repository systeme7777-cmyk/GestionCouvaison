/* Freemium : 3 khawatim gratuits, les autres se débloquent après paiement (téléphone activé sur Supabase)
   ou avec un code d'activation (un code = un seul téléphone).
   Seules les empreintes SHA-256 des codes sont stockées ici. */
(function(){
const PEPPER="GIGABYTES-ANSAR|v1|";
const CODES=new Set(["bff7a0c44a29191538254255a151afcb65d7c82949b133ce351dac1c28473e41", "48ad73fd48302581220aee12adfe87b67f134bc2d30e2e7640aad24765888d91", "d618bf374bd64fd35955b6c042433f2856eaccc74a56b0b5b9351f6746834df5", "5a929b3330460017a3493dcbfc15c29346140a88fc8e978eb8b9b7f713faefa3", "39a77bfeb67353b458c2c10ce0562cc979d90b7023cb92bb7af7d97d9236a8a2", "a7febb55176135647c8ef9e10002173c7fd3ed41502af09a90da0a4fb7d1c5ce", "4c973e310507a56203ddf538dec6f0f17789930cc8ef819233f6ef9a9d625733", "6e384f006e47c8544a577ab3fe0ff34af094f9edc8f010001565b7dbf2a4c2bd", "8a3a3d3ef5e5f9fd92004263b20f152b3bf63dbaee0d839336d7f1c7df393dd7", "26a2a8cb89b5cfb0ceed97d17554b8648c2c4f809e37bcf487724e65c501fa2e", "a2d7c0fe0dd8048c8e872de51c0db6e43abff576a120093a9ff40447295b2d1e", "11fb4d7033017944619a26e68e14988feed8d32c7a9d71f832dcc02b77c43075", "f5db18ed926d0d70649c0099a21290a86c29d6d7f5d49bb77fd715cfea8e5a29", "b559d19f2e237a7cbe2ae8535de29f3dced1c45c46e131e5c98fd6d3b72cdf0e", "b010a216aeecbef17d0539b99397c432ff2afa182595e6aff774fcd13dd1faf2", "dcab6a4ebba1289fe59d7069de1ab8eea1ba351c1ed8f597b7235af1dab07dc4", "ff4552ad64a176cf3192e2d00437f3a67dc916438d116ce4fdd1f04c3d0293ec", "d54271c5e4a71f8762856dae06d840a1d388df29e6404f7fb7eac93fb6d19461", "7e02f0dcbeb8e1bc2d17c438c9e1f6df0c6036aa7e36a8ff775af4beed79bdf6", "c526822b0030e778dbc5167c12c4d7ca295a33d0ee1c598557e7d9d065852499", "86fddedf2b96fc2cbe21caa9d95f82abc28d38ba5d0274c97164ba87247308e9", "4b8fafe4f99c937054d4580dc4005d20ad2ef993978d4041ad2689a03101ecd6", "2e8f841d00c0b86844bb51b1f6ffb0043b8ac5e5ce1e852f8194a3d54416d028", "a2fdf288d2f2f63afbd4808485bd4d8314bcf6b5b30c1f39d12d84142815b40b", "29899e3165f4cc1a588ac777c57ec540a2b17c365ca16d0a89408ee6807f2e6f", "4ddb660b88af26afffdb2bf2aaaa0b9829ff18146f99e20ca84a15414013341b", "d6f2d2de8a00ecd6bcc1d0b0eb73b75f14f458de84630489677a3a91f76be6c1", "27900b8cd3917775285457b76e3d41cc6805d88d404c744d903cc67d008fa9f0", "5beddf7c791c9f36738895710b28d06d078777decd929cfff1247fe7806d15c3", "267f208c06c816c0823e609fee0d6aea28c608a1200b191fa2130d52d69cac8c", "87ec3fad2e6b34e9104aa4ebaf60483b8234ac62f0c2587a87b50a2293e1da60", "d5c6219e4c0e91425fc02d0f89c6fd917d4dec6de7c0eb25148f50f322cdb1c4", "3329c6784562be485a216594c068f057d5197284a2ab3aa95be27c3edec83cc9", "0a2fd6eec60ad86b848646f2f6b0c0ffc452143f781af1b6a02f76368f83752f", "075d5fde3f2baf9826a1d806464b65ab1265efdd54ac7429ef9717c22b4c1d4f", "c58239d9038a4341e8feab387ddde84036bf499d84d8cdf4f87dd3726e726c63", "c59c227e04ab091e2b0f100ec7bed4f324cef7882fe07bdaf0500540acd1a686", "12d8b676bb92a4de7a4a411fb4eabe7c49720bbd88f7de3fc5a55a929b99a8bf", "e92f95fd285e9bd6e492efa675f2ee8df6b86268294bf2718c587a1e2756bdbc", "0f631ed43b9a1a09f088ee966a6ece560bbd8f6318dffd78e9126928149594a4", "9f86e8070200de04f654de430f1426da9adbe11e81bc7886c540026345dea7e5", "29508cf877d247784cd50688ab5ac2328ef5d2b6e8dd4e7b115235a45b1edff9", "452767c8edf0fbb97affddc17b524cce720974e31be81fe20b64b787dbde4b6f", "88c55ec98ff725d21a128d648f6004918c07ca9133e6e63aef90fbb061de0a21", "715b5f96b07afe13a6d5c1e7c029e10ce6345e9798e62788d96421db805b44d7", "93193abe2833445a4b3d568bd4a7553f13098b6a5d8844b5179fb8d6d2ae57c9", "6251f53c3df5267a17025b5c5319927cbea7d88be9da5b3f2c7bc31407fc07d2", "7f3bbd11e8b1d1ea5a0d97c88751548e8d80562e5c839ea31bc5fdee86500d3c", "25deaf07b8ba1c53af9ebb215178997d0e32d5bd539681c8e200ee8508772f1d", "7226db37382b256c5a6233798324ecadea85baf5d5a06990cdc9727705c937bc", "4f4c91a2884cdb3bb53497016f2db1b9f0b50af22d517538b53523cdd44e6324", "7e059d806de8368b8b3966cd77d65bf8181da13a9aba3b6a16a9843bab446f62", "c34ba7f6e8ae84c3e5cef451fcdd7370625c8fd848728db8fa9cb7b16b52dbc2", "388b66d9b77187a0fa08484774edd9511daaf8dae529ad00f3f1128844c8cbaf", "a6a9d800c2d7e1474d4b5c08c7ea9b73c4b642ac3c773d4bd8820e629386790d", "4911e41ec019904a638db5ef6df77f6052a56975e290e5fa08c93e315061c174", "10f2ee06e990ae19a6754883719acc7b1b26107763aa086b580d3db52dc59530", "ab7ce75c2942c1e0d5265e22cc1a89715828fa7c667b8c262e48451e09c765f9", "83dde255b265b8415de5a5c959beb3c70b3255bcc976f88d156e2820219ca406", "7695a1be2cf7267fa04b234db44a9e4a240442edad3ccc6dc16b051366751f24", "cbe539d1ff683e6f434c7db1e615df8552185b1eee92a20873950b249d9f70cc", "10879cca7f973d5ff2a47db2cce3a25f0a0ee1c4e8905029ba7de2de023c813f", "435e058f096329e23eee8893ae2b7f37ff058e2a90576f8918f79d57fa64a59a", "457515901cf3808fbc31a4807578b302dbe0a69b804a7f62e04d635d5c1aa02e", "46a94eefb036eb6c01552e6ccc5da29e81156a0a3ce96411819ff763e5b52f9b", "702a0873076106287e448573053b6bd09d2a508f4382ff8a1414969a37f97a8e", "afce26b0c1355a8ac44aff13b1375ea460ef6faabeef6db02af7c248f5ccdbc8", "03e587e867f0bcb04b230ab751e6bb6dde2a1c58882ed177fec83b2577a2a5db", "9bd47e581eb2228791fa4584efd92312cac9f23887a80856ffd18ae604def34c", "70e1640b4163dff47b63efce4b7a39043e189bd4bd74307da63bd7351512f407", "3e4ac9ac587fa39070f41a59118519c22fe49796c27d880fb74d2095c7bef8a1", "aac9c7d43ba3cd34dbc53b5b88949ce12370c6e6482689178290f944a14398b5", "393947f89a6ee74e1fe5968705cf12d936cccba42c0c8934cc656c5a30813cf6", "b6ad6e67c5477a3fb44e98d71a59c39599b76e5f82ae95f96e9fe1e1cda674f0", "ce4a5b158c37b66e15faa8648d15c9e4cb1065458b3267d8c5d891a9aa1e0054", "3dfa2d6566ab74944877c60bc7590cf88edf03106c9fc1052ec1a5a8d36a8797", "3ebe293fa1df7ce13792c5d4280965fccf0161be12f9a0f528c7aa3e5ea692fe", "8d1723835e4102969a6ebf5899fec94404739c86f1192e1a6b84cf5bada47096", "2b8ea18565a9734bd26781d1164efa5436ba88f75ef19719f7a10d37a5996e3c", "104744fb33922aff46ee34eccce09df9863615cee028245cfc7efd051651a007", "ecbd49d592de4a323230d7bf8687450a8cce8b909b8e9664fdc1695a54314d3a", "37153465848ed5abf81601bd3af7bf4975bf83d86a456f8f1a36eb3969083c81", "dac3eefd77748051cad9e329337516774249cde6b6f447a5e0b0bbd3c4245f49", "177532190682036a8d6eb6a1d7c95a41052fb8309a0e1825b24e9578ddda63eb", "001807a04c5f438a893fcabcd5a7f17c621d560c39f5141dfdd3dd19e43c1c99", "33e91012a0d34e6e64a1276bb010e5843cabc8c93b64fde6b4276297f1ab45f2", "3dfbb7e2c1ea19e7905fda00389fb2806329b7bbc31203debca0e330148e2973", "20405e1f79d138b5b3318e09bef602387161523bdd67936e446f5fcd26821de7", "a6102e19082038a59149bcc621a5a81f860c47dc4eb37ab9bf0a80c119bd0ee5", "aa2e81418174fea42f9a40a817a1f696008b671887fd56e121a3fc79d4cb4b5d", "f76036e3dd83df2131d0baeec5ba8f0d356d9fe8ba323101978a67100ed81bb8", "af3f8643b55c8b9c5872dd6f6f70bfdea2c7bab320ae18629a8088e1cfd5deb3", "1aa85e6066fbd4615e0106cd303aad4009b002e97105035303cea73ae0ec0612", "752341976360d22dced3b53946e40dad6493f39d07a1e2556e72b8156fbd4b58", "81bd2bc0f3b255bbbc6caa5721d0e704773b396da60766ba343fab6e51c6bab3", "063b12ece8122bf49f0ac2fc8447b16974a277fcd7d9c9871dce9599bdb05dbf", "ee0e4be27a9631f127a9dc354d40c371678a82b29b414000807dcde3f67aba33", "5603bced7ed13c57f2066d5f0f8db3c47df887f1d49464ed43d7b9526fe6a721", "cec0359570e4ca17064bf2e4ea8316603752528fc13c051a221f0d03714d051d", "39c09f77e24ccbfce8926706564de7462f32bfa0ecdb1bee04131bb2786f110b", "01e584085ff6f44d3dd09228bd2ff3fa87194b432141515480249e496191985a", "e9b525cdf79ff06daa9efbfc42870422ff55980c3a720de4b63a4733decb103f", "62cb92dbcb7dd7f004348c27472177c8792d2ff0699e5d173d22ead4a6387128", "3ff55a9af782e15f1b6aa17906dca6f59fb2a1dabed752f03f958093e1e5b9f7", "f1cec931be00ece757bb9177102155378e92a1bc5aa5753df8be94ae61344c81", "61c5b36a5609502cbb74f33eb01de5f38497e92e99cef4f744dd7b48588d0d33", "fa09606a8281cabd2bc16aee6e33ae2ee85c3e2faff584ab607c7158da35bfe8", "5a1e370c49e85eb17996d5372d588988ebca9d8c98a647ae7335bdc0b136c9e4", "499198704ae34382cafd02b18d30f311746f9685bc1c99eeb222dd63222d885d", "560635778572d04f585083462ab1cf50459fabd3d8a0997b22596a65b248a950", "be53da18c93f6f06acf98332114e3a949f39af3ebef9a461c4ef9d49c5eee692", "9dc2a9ca42285d1045b17c4edff2c03708702886c65286f3922ffa383979297b", "79f47a7d096cdcc90ac638fe6f9913addf2c683ac36f95bcc99d9a04f2789d38", "ac14454e0d67f0601d43fe31ea190af0cb51303e496ef06a19f5efaafccbfc70", "7a5956f8032a33ffdecfe48be3664a98cb4c5506d77325bf974dddb27f5d7df9", "bb74689b0ac8fdbb923f87025cc5d90b2a25c75b6b1636bf58f370fc246e4522", "fec740abe56cff7bcd3aca5c5e50763b5cce90627249c60efc385fc6c1e12c8c", "23f58f1c744478de3149c79579f466cf1e9decac6e259cc9f57ad632348b2adb", "946285d081885df5e4db1d963717f15d63646e0a1a8ebb032c42729c6f3c6696", "032377fe60be79cf248a56b4e9bc05e2fe35a83b0b5201ecf1557ff4c6845ae1", "20dbe5d07f55768b0e4a666b003efacb30817826d0b38342c2f9dcfafc7d3726", "108e8f1cebee64b08fa30a93e77f99cf9fc6cbb7da57883498063bf30f79b0fe", "96d02318e2da8dbf1beaf01a0a6d24b9832228fdcdd3eac65267c99043ad4efd", "4d28975cbefd0659a63b220b1482cb73fdd8d42b13aa4ad444b0e35d52afb364", "1dc094760958da6fc15ead4266d9eb3c2530ed34dd3b3127a9f4c0adca547a2a", "f4ed771f882d40adb41a808428af3d7d3d8e0847aa7d4f52310e2244fdb7f71e", "d4d6985dac0549b1d973cdf0926cf7376f9c30cf129c5c19fcad52b0a77c0871", "c4a0d4bdbe780b127325bbacc0a107b977af47fe79bdcc789904914665ad3d6d", "080e7ffedb219405333656eb32a3e8411c19eca8b926bf776f8006f26bebd167", "9fffb086a07e4ada3a99582cd5e6d629116961bad31f1e1ea840242543bfe6df", "6461b6aef57aa23cd3d7207c049db6627c87420ba884b87014c2e0697f985d0e", "1061f4d83bd1f29645e8cc3f04499f0e8beb639398972914c2edb22b6dde491a", "d19ce836170b5f2f136c4e997d826225903f0180cf8f98a9ad27f590ec730269", "2c26ae9dad48cdf6de0ddb1290de078b1f13a0d1214144029ddf18b5d967a5aa", "96e677d1e531e00be3d1ea9f54d6756642c4ffc256cc565acc68cbbc8f891a94", "8f1570d59d73798e169707bfbcc0a12643d7b00b2f585aa7090a545be205f980", "db6d5872e5e97d6ccf8dce5645a097586b556e6f2dddba05018fefa801e3161b", "9b9edda162cbdf4a76a4c684d4b3ffea82950aea6f4b98d8ebd7fbe9caf65d9e", "2a47e08559192237f169eaed64b8827050b2e2dd8a477d1f17c4aa09b88b79f5", "56a09678a769fe0616d373406d705a6636d4c48b5b0501b84ee7557bf1005111", "95e7485d2b02914258814f7f8caf083749361ae2d1b2663c8b0908565f336cb3", "5632679a7eeb78c27840a199247bdd72c970b9ddbea50dac0e2343c5620444f4", "ef189a0af456ac5db38fcaead7694734c371fe3e5ae8a68cf3a4ab888dc69c4e", "8d8995ec2690c2acb0a94b62b6b83cfaa5b2cd1fd008c4d648aabda3f9077d1f", "045314db5758b9f87b776627ad0f0e59a864ff9923e8f7f65ac3e202182c254d", "f63dee5f135dac0f769f5b1851854f42459e34173369801b56a30a82bc19422d", "39f89cba037d5dac92d653646e8877bb94e82daa4f5ee0f40ec379c5b1bcdcf9", "b3cc0c167db102e76d5e8b928a8b2b858819863c783af08e32efc407598d6a2c", "da2fc494569ea6495b1b53654b2293c81305b92aed6e92b3a874d66b6adf9ebe", "59a594fa7a952ea24b9b30650adbd799daf13dd0ce8af57af298be70df8f8231"]);
function sha256(str){
  const K=[0x428a2f98,0x71374491,0xb5c0fbcf,0xe9b5dba5,0x3956c25b,0x59f111f1,0x923f82a4,0xab1c5ed5,0xd807aa98,0x12835b01,0x243185be,0x550c7dc3,0x72be5d74,0x80deb1fe,0x9bdc06a7,0xc19bf174,0xe49b69c1,0xefbe4786,0x0fc19dc6,0x240ca1cc,0x2de92c6f,0x4a7484aa,0x5cb0a9dc,0x76f988da,0x983e5152,0xa831c66d,0xb00327c8,0xbf597fc7,0xc6e00bf3,0xd5a79147,0x06ca6351,0x14292967,0x27b70a85,0x2e1b2138,0x4d2c6dfc,0x53380d13,0x650a7354,0x766a0abb,0x81c2c92e,0x92722c85,0xa2bfe8a1,0xa81a664b,0xc24b8b70,0xc76c51a3,0xd192e819,0xd6990624,0xf40e3585,0x106aa070,0x19a4c116,0x1e376c08,0x2748774c,0x34b0bcb5,0x391c0cb3,0x4ed8aa4a,0x5b9cca4f,0x682e6ff3,0x748f82ee,0x78a5636f,0x84c87814,0x8cc70208,0x90befffa,0xa4506ceb,0xbef9a3f7,0xc67178f2];
  const bytes=new TextEncoder().encode(str), l=bytes.length;
  const n=((l+9+63)>>6)<<6, m=new Uint8Array(n); m.set(bytes); m[l]=0x80;
  const bl=l*8; for(let i=0;i<4;i++) m[n-1-i]=(bl>>>(8*i))&255;
  let H=[0x6a09e667,0xbb67ae85,0x3c6ef372,0xa54ff53a,0x510e527f,0x9b05688c,0x1f83d9ab,0x5be0cd19];
  const w=new Uint32Array(64), r=(x,k)=>(x>>>k)|(x<<(32-k));
  for(let o=0;o<n;o+=64){
    for(let i=0;i<16;i++) w[i]=(m[o+4*i]<<24)|(m[o+4*i+1]<<16)|(m[o+4*i+2]<<8)|m[o+4*i+3];
    for(let i=16;i<64;i++){const s0=r(w[i-15],7)^r(w[i-15],18)^(w[i-15]>>>3), s1=r(w[i-2],17)^r(w[i-2],19)^(w[i-2]>>>10); w[i]=(w[i-16]+s0+w[i-7]+s1)|0;}
    let [a,b,c,d,e,f,g,h]=H;
    for(let i=0;i<64;i++){
      const t1=(h+(r(e,6)^r(e,11)^r(e,25))+((e&f)^(~e&g))+K[i]+w[i])|0;
      const t2=((r(a,2)^r(a,13)^r(a,22))+((a&b)^(a&c)^(b&c)))|0;
      h=g;g=f;f=e;e=(d+t1)|0;d=c;c=b;b=a;a=(t1+t2)|0;
    }
    H=[H[0]+a,H[1]+b,H[2]+c,H[3]+d,H[4]+e,H[5]+f,H[6]+g,H[7]+h].map(x=>x|0);
  }
  return H.map(x=>(x>>>0).toString(16).padStart(8,"0")).join("");
}
window.__sha256=sha256;
const KEY="cm-activation", USED="cm-codes-utilises", LIC="cm-licence";
const GRATUITS=new Set(["home","c1","c2","c3"]);
const WHATSAPP="221786870707";
const SB="https://brjygurugytgfbhioxkw.supabase.co/rest/v1/rpc/";
const SB_KEY="sb_publishable_oeLV_qL2oOWBk8ywLyMYzQ_8aqYXHmo";
function get(k){try{return localStorage.getItem(k);}catch(_){return null;}}
function set(k,v){try{localStorage.setItem(k,v);}catch(_){}}
const $=id=>document.getElementById(id);

/* Identifiants du téléphone : long (ANDROID_ID) pour les codes, court (8 caractères) pour le paiement */
function androidId(){ try{ if(window.CMAndroid&&CMAndroid.deviceId){ const d=CMAndroid.deviceId(); if(d) return d; } }catch(_){} return ""; }
function deviceLong(){
  const a=androidId(); if(a) return "a:"+a;
  let d=get("cm-device");
  if(!d){ d="w:"+Array.from({length:16},()=>"0123456789abcdef"[Math.floor(Math.random()*16)]).join(""); set("cm-device",d); }
  return d;
}
const ALPHA="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
function idCourt(){
  const h=sha256("CMID|"+deviceLong()); let out="";
  for(let i=0;i<8;i++) out+=ALPHA[parseInt(h.substr(i*2,2),16)%32];
  return out;
}
const ID=idCourt(), ID_AFF=ID.slice(0,4)+"-"+ID.slice(4);

function actif(){ const a=get(KEY); return (a&&CODES.has(a)) || get(LIC)===ID; }
async function rpc(fn,body){
  const ctrl=new AbortController(), t=setTimeout(()=>ctrl.abort(),15000);
  try{ const r=await fetch(SB+fn,{method:"POST",signal:ctrl.signal,headers:{"apikey":SB_KEY,"Authorization":"Bearer "+SB_KEY,"Content-Type":"application/json"},body:JSON.stringify(body)});
    if(!r.ok) return "erreur"; return await r.json(); }
  catch(_){ return "reseau"; } finally{ clearTimeout(t); }
}
function debloque(){ set(LIC,ID); $("gate").hidden=true; if(window.majVerrous) majVerrous(); }

/* Écran « Débloquer » */
const msg=$("gate-msg");
$("gate-id").textContent=ID_AFF;
$("gate-wa").href="https://wa.me/"+WHATSAPP+"?text="+encodeURIComponent("Bonjour, je veux activer Carrés Magiques.\nMon identifiant : "+ID_AFF);
$("gate-x").addEventListener("click",()=>{ $("gate").hidden=true; });
async function verifier(silencieux){
  if(!silencieux){ msg.textContent="Vérification…"; }
  const r=await rpc("cm_statut",{p_device:ID});
  if(r===true){ debloque(); return true; }
  if(!silencieux) msg.textContent = r==="reseau" ? "Connexion internet nécessaire pour vérifier." : "Pas encore activé. Envoie ton identifiant sur WhatsApp, puis réessaie après le paiement.";
  return false;
}
$("gate-chk").addEventListener("click",()=>verifier(false));

/* Code d'activation (un code = un seul téléphone) */
const inp=$("gate-code"), err=$("gate-err"), btn=$("gate-go");
inp.addEventListener("input",()=>{ let v=inp.value.toUpperCase().replace(/[^A-Z0-9]/g,"").slice(0,12); inp.value=v.replace(/(.{4})(?=.)/g,"$1-"); err.textContent=""; });
let busy=false;
async function tryCode(){
  if(busy) return;
  const raw=inp.value.toUpperCase().replace(/[^A-Z0-9]/g,"");
  if(raw.length!==12){ err.textContent="Le code contient 12 caractères."; return; }
  const h=sha256(PEPPER+raw);
  if(!CODES.has(h)){ err.textContent="Code invalide."; inp.classList.add("shake"); setTimeout(()=>inp.classList.remove("shake"),400); return; }
  busy=true; btn.disabled=true; btn.textContent="Vérification…"; err.textContent="";
  const res=await rpc("cm_code_licence",{p_id:sha256("GIGABYTES-ANSAR|used|v1|"+raw),p_device_long:deviceLong(),p_device:ID});
  busy=false; btn.disabled=false; btn.textContent="Activer";
  if(res==="ok"){ let used=[]; try{used=JSON.parse(get(USED)||"[]");}catch(_){} used.push(h); set(USED,JSON.stringify(used)); set(KEY,h); debloque(); return; }
  if(res==="deja"){ err.textContent="Ce code a déjà été utilisé sur un autre téléphone."; return; }
  if(res==="invalide"){ err.textContent="Code invalide."; return; }
  if(res==="reseau"){ err.textContent="Connexion internet nécessaire pour activer (une seule fois)."; return; }
  err.textContent="Activation impossible pour le moment. Réessayez.";
}
btn.addEventListener("click",tryCode);
inp.addEventListener("keydown",e=>{ if(e.key==="Enter"){ e.preventDefault(); tryCode(); } });

/* Espace vendeur (5 appuis sur le sceau de l'accueil) */
const vmsg=$("vd-msg"), vpin=$("vd-pin"), vdev=$("vd-dev");
vpin.value=get("cm-pin")||"";
vdev.addEventListener("input",()=>{ let v=vdev.value.toUpperCase().replace(/[^A-Z0-9]/g,"").slice(0,8); vdev.value=v.replace(/(.{4})(?=.)/,"$1-"); vmsg.textContent=""; });
$("vd-x").addEventListener("click",()=>{ $("vendeur").hidden=true; });
$("vd-go").addEventListener("click",async()=>{
  const d=vdev.value.replace(/[^A-Z0-9]/g,"");
  if(d.length!==8){ vmsg.textContent="L'identifiant contient 8 caractères."; return; }
  vmsg.textContent="Activation…";
  const r=await rpc("cm_vendeur_activer",{p_pin:vpin.value.trim(),p_device:d});
  if(r==="ok"){ set("cm-pin",vpin.value.trim()); vmsg.textContent="✓ Téléphone "+d.slice(0,4)+"-"+d.slice(4)+" activé. Le client appuie sur « J'ai payé · vérifier »."; vdev.value=""; return; }
  vmsg.textContent = r==="pin" ? "PIN incorrect." : r==="format" ? "Identifiant invalide." : r==="reseau" ? "Pas de connexion internet." : "Erreur, réessayez.";
});

window.CM={
  acces:id=>GRATUITS.has(id||"home")||actif(),
  ouvrir:()=>{ msg.textContent=""; $("gate").hidden=false; },
  vendeur:()=>{ vmsg.textContent=""; $("vendeur").hidden=false; },
  id:ID_AFF
};
/* Au démarrage : si le vendeur a déjà activé ce téléphone, il est débloqué automatiquement */
if(!actif()) verifier(true);
})();
