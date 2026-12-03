// Plugin de desenvolvimento. Gera camadas e interações nativas no arquivo aberto.
const c = { paper: '#EDF3EC', white: '#FFFFFF', ink: '#163832', muted: '#41625A',
  teal: '#086458', red: '#A12D36', pond: '#B9DFD3' };
const regular = { family: 'Inter', style: 'Regular' };
const bold = { family: 'Inter', style: 'Bold' };
const states = [];
const links = [];
const frames = new Map();

function paint(hex) {
  const value = parseInt(hex.slice(1), 16);
  return [{type:'SOLID', color:{r:(value >> 16) / 255, g:((value >> 8) & 255) / 255, b:(value & 255) / 255}}];
}

function box(parent, name, x, y, width, height, fill, radius = 0) {
  const node = figma.createFrame();
  parent.appendChild(node);
  node.name = name;
  node.x = x;
  node.y = y;
  node.resize(width, height);
  node.fills = paint(fill);
  node.cornerRadius = radius;
  return node;
}

function text(parent, content, x, y, size=14, color=c.ink, strong=false) {
  const node = figma.createText();
  parent.appendChild(node);
  node.fontName = strong ? bold : regular;
  node.fontSize = size;
  node.fills = paint(color);
  node.characters = content;
  node.x = x;
  node.y = y;
  return node;
}

function button(parent, content, x, y, width, target, style='neutral') {
  const colors = {neutral:[c.paper,c.ink], primary:[c.teal,c.white],
    danger:[c.red,c.white], disabled:['#DBE5E9','#607781']};
  const [background, foreground] = colors[target ? style : 'disabled'];
  const node = box(parent, content, x, y, width, 33, background, 4);
  const title = text(node, content, 0, 0, 12, foreground, true);
  title.x = (width - title.width) / 2;
  title.y = (33 - title.height) / 2;
  if (target) links.push([node,target,0]);
  return node;
}

const routines = ['Olhar para os lados','Bater a asa'];
const artwork = {
  body: '<path d="M201 216 C177 216 167 200 160 192 C157 237 185 266 211 275 C254 292 342 290 388 265 C443 236 414 193 363 185 C313 174 259 180 230 199 C220 207 210 213 201 216Z" fill="#FFD464" stroke="#613C24" stroke-width="3.2" stroke-linejoin="round"/><path d="M217 253 Q268 276 318 269" stroke="#F3AD48" stroke-width="2.5" fill="none"/>',
  wing: '<path d="M332 218 C340 200 363 198 380 206 C394 212 406 217 423 217 C427 228 406 247 384 250 C360 255 339 243 332 218Z" fill="#F8B746" stroke="#613C24" stroke-width="3.2"/><path d="M359 224 Q375 235 392 231 M364 231 Q379 241 403 237" stroke="#B46B31" stroke-width="2" fill="none"/>',
  waves: '<ellipse cx="299" cy="274" rx="172" ry="33" fill="none" stroke="#7EB7AF"/><ellipse cx="300" cy="274" rx="139" ry="25" fill="none" stroke="#7EB7AF"/><ellipse cx="300" cy="276" rx="115" ry="16" fill="#85BCB2"/><path d="M106 266h39m300 9h45m-49 15h70" fill="none" stroke="#D2EDE2" stroke-width="6" stroke-linecap="round"/>'
};

function addState(phase, key, name, fields={}) {
  states.push({phase,id:phase+'/'+key,name,...fields});
}

for (const phase of [2,3]) {
  const k = key => phase+'/'+key;
  addState(phase,'home','Controle manual');
  addState(phase,'left','Cabeça à esquerda',{head:-32});
  addState(phase,'right','Cabeça à direita',{head:32});
  if(phase===3) {
    addState(phase,'up','Asa para cima',{wing:42});
    addState(phase,'down','Asa para baixo',{wing:-40});
  }
  addState(phase,'center','Pato centralizado',{status:'Pato centralizado',detail:'Arraste uma articulação ou use o sensor.'});
  addState(phase,'waiting','Conexão USB',{status:'USB conectada em COM9',detail:'Aguarde a primeira leitura ANG.',next:k('ready')});
  addState(phase,'ready','Leitura disponível',{status:'Dados do sensor disponíveis',detail:'Defina a posição neutra para controlar o pato.'});
  addState(phase,'sensor','Controle pelo sensor',{status:'Controle pelo sensor',detail:'Incline o sensor a partir da posição neutra.',head:23,wing:phase===3?14:0});
  addState(phase,'lost','Sinal interrompido',{status:'Sinal do sensor interrompido',detail:'Pato centralizado. Aguarde novas leituras.'});
  addState(phase,'demo','Simulação ativa',{status:'Simulação ativa',detail:'As posições da simulação são sintéticas.',head:-27,wing:phase===3?12:0});
  for (const slot of phase===2?[1]:[1,2]) {
    const sample = slot===1 ? {head:-32} : {wing:43};
    addState(phase,'edit'+slot+'a',routines[slot-1]+' / edição',{slot,points:0});
    addState(phase,'edit'+slot+'pose',routines[slot-1]+' / posição alterada',{slot,points:0,posed:true,...sample});
    addState(phase,'edit'+slot+'b',routines[slot-1]+' / primeira posição',{slot,points:1,...sample});
    addState(phase,'edit'+slot+'return',routines[slot-1]+' / retorno ao centro',{slot,points:1,posed:true});
    addState(phase,'edit'+slot+'c',routines[slot-1]+' / pronta para salvar',{slot,points:2});
    addState(phase,'saved'+slot,routines[slot-1]+' / rotina salva',{
      saved:slot,status:'Rotina salva',detail:'Use o botão da rotina para reproduzir.'});
    addState(phase,'custom'+slot+'0',routines[slot-1]+' / pose gravada',{
      play:slot,saved:slot,step:1,...sample,next:k('custom'+slot+'1')});
    addState(phase,'custom'+slot+'1',routines[slot-1]+' / retorno gravado',{
      play:slot,saved:slot,step:2,next:k('finish')});
    const sequence = slot===1 ? [{head:-32},{},{head:32},{}] : [{wing:43},{},{wing:43},{}];
    sequence.forEach((pose,i)=>addState(phase,'play'+slot+i,
      routines[slot-1]+' / posição '+(i+1),
      {play:slot,step:i+1,...pose,next:i<3?k('play'+slot+(i+1)):k('finish')}));
  }
  addState(phase,'finish','Rotina concluída',{status:'Rotina concluída',detail:'O pato permanece na última posição.'});
}

function placeSvg(parent, name, content){
  const node=figma.createNodeFromSvg('<svg xmlns="http://www.w3.org/2000/svg" width="600" height="350" viewBox="0 0 600 350">'+content+'</svg>');
  parent.appendChild(node);
  node.name=name;
  node.fills=[];
  node.x=45;
  node.y=9;
}

function drawDuck(parent, head, wing, twoAxes) {
  const shift=41*head/42;
  const beak=296+shift;
  const eye=shift*.62;
  placeSvg(parent,'Reflexos do lago',artwork.waves);
  placeSvg(parent,'Corpo fixo',artwork.body);
  placeSvg(parent,'Asa articulada','<g transform="rotate('+(-wing)+' 343 221)">'+artwork.wing+'</g>');
  placeSvg(parent,'Cabeça articulada','<ellipse cx="'+(296+shift*.15)+'" cy="149" rx="56" ry="58" fill="#FFE18C" stroke="#613C24" stroke-width="3.2"/>'+
    '<ellipse cx="'+(276+eye)+'" cy="142" rx="4.5" ry="6" fill="#23302B"/><ellipse cx="'+(313+eye)+'" cy="142" rx="4.5" ry="6" fill="#23302B"/>'+
    '<g transform="translate('+beak+' 0)"><path d="M-25 163 C-18 150 19 150 27 163 C18 184 -17 184 -25 163Z" fill="#E97F3D" stroke="#613C24" stroke-width="3"/>'+
    '<path d="M-19 165Q2 172 19 165" fill="none" stroke="#9C4D35" stroke-width="1.6"/></g>');
  text(parent,'← Cabeça →',306,61,13,c.teal,true);
  if (twoAxes) text(parent,'↕ Asa',493,203,13,c.teal,true);
}

function degrees(value,negative,positive) {
  const direction = value===0?'Centro':value<0?negative:positive;
  return direction+'  '+(value<0?'−':'+')+Math.abs(value)+',0°';
}

function hit(parent,name,x,y,w,h,destination,event) {
  const region=box(parent,name,x,y,w,h,c.white);
  region.fills=[];
  links.push([region,destination,0,event]);
}

function drawScreen(state,index) {
  const {phase,id,name}=state;
  const twoAxes=phase===3;
  const k=key=>phase+'/'+key;
  const key=id.split('/')[1];
  const content=box(figma.currentPage,'Etapa '+phase+' / '+name,
    (index%4)*1195,Math.floor(index/4)*760,1136,698,c.paper);
  frames.set(id,content);
  text(content,'Pato Interativo',24,18,30,c.ink,true);
  text(content,twoAxes?'Etapa 3   /   Cabeça e asa':'Etapa 2   /   Cabeça',24,55,14,c.muted);
  const usb=['waiting','ready','sensor','lost'].includes(key);
  text(content,'Porta USB',588,35,13,c.ink,true);
  button(content,'COM9',655,27,77,null);
  button(content,'Atualizar portas',739,27,112,usb?null:k('home'));
  button(content,'Conectar USB',858,27,111,usb?null:k('waiting'),'primary');
  button(content,'Desconectar',976,27,131,usb?k('home'):null);
  text(content,key==='ready'||key==='sensor'?'USB recebendo dados do sensor'
    :usb?'USB conectada, aguardando dados':'USB desconectada',859,64,12,c.ink,true);
  const visual=box(content,'Área do pato',24,88,720,564,c.white,4);
  text(visual,'Pato virtual',15,14,21,c.ink,true);
  const pond=box(visual,'Lago',15,50,690,405,c.pond);
  const head=state.head || 0;
  const wing=state.wing || 0;
  drawDuck(pond,head,wing,twoAxes);
  for(const [index,label] of ['Cabeça  /  ANG X',twoAxes?'Asa  /  ANG Y':'Asa  /  etapa 3'].entries()) {
    const read=box(visual,label,15+index*350,467,340,62,c.paper,3);
    text(read,label,12,7,12,c.muted);
    const value=index===0?degrees(head,'Esquerda','Direita'):twoAxes?degrees(wing,'Baixo','Cima'):'Bloqueada';
    text(read,value,12,24,24,c.ink,true);
  }
  text(visual,key==='sensor'?'Incline o sensor. Centralizar retorna ao modo manual.'
    :state.play?'Reprodução em andamento. Use Parar para interromper.'
    :twoAxes?'Arraste a cabeça para os lados e a asa para cima ou para baixo.':'Arraste a cabeça para os lados.',15,538,13,c.muted);
  const source=box(content,'Modo de controle',758,88,352,179,c.white,4);
  text(source,state.status || (state.slot?'Edição da rotina':state.play?routines[state.play-1]:'Controle manual'),14,12,15,c.ink,true);
  text(source,state.detail || (state.slot?'Mova o pato e capture posições.':state.play
    ?'Posição '+state.step+' de '+(state.saved?2:4):'Arraste uma articulação para experimentar.'),14,37,12,c.muted);
  button(source,'Controle manual',14,61,158,(usb || key==='demo')?k('home'):null);
  button(source,key==='demo'?'Parar simulação':'Iniciar simulação',179,61,158,
    usb||state.slot||state.play?null:key==='demo'?k('home'):k('demo'));
  button(source,'Definir posição neutra',14,100,158,key==='ready'||key==='sensor'?k('sensor'):null);
  button(source,'Centralizar',179,100,158,state.slot
    ?k('edit'+state.slot+(state.points===0?'a':state.points===1?'return':'c')):k('center'));
  button(source,'■  Parar',14,139,158,state.play?k('home'):null,'danger');
  const side=box(content,'Rotinas de movimento',758,278,352,374,c.white,4);
  text(side,'Rotinas de movimento',14,13,20,c.ink,true);
  if(state.slot) {
    const prefix='edit'+state.slot;
    text(side,'Editar '+routines[state.slot-1].toLowerCase(),14,55,15,c.ink,true);
    const list=box(side,'Posições capturadas',14,85,324,182,c.paper,4);
    if(state.points>0) text(list,state.slot===1?'1.  Cabeça −32,0°':'1.  Asa +43,0°',14,13,14,c.ink);
    if(state.points>1) text(list,'2.  Centro +0,0°',14,39,14,c.ink);
    button(side,'+  Capturar posição',14,280,158,state.posed?k(prefix+(state.points===0?'b':'c')):null);
    button(side,'Desfazer',179,280,158,state.points>0?k(prefix+(state.points===1?'a':'b')):null);
    button(side,'Cancelar',14,322,158,k('home'),'danger');
    button(side,'Salvar rotina',179,322,158,state.points>=2?k('saved'+state.slot):null,'primary');
    if(!state.posed && state.points<2) {
      const location=state.slot===1?[270,96,150,122]:[368,207,118,69];
      hit(pond,'Arrastar articulação',...location,k(prefix+(state.points===0?'pose':'return')),'ON_DRAG');
    }
  } else {
    for(const i of [1,2]) {
      const item=box(side,'Rotina '+i,14,53+(i-1)*149,324,135,c.paper,4);
      const available=i===1 || twoAxes;
      text(item,routines[i-1],12,12,15,c.ink,true);
      text(item,available?(state.saved===i?'2 posições  /  1,50 s':'4 posições  /  3,00 s')
        :'Disponível na etapa 3',12,39,13,c.muted);
      button(item,i===1?'Editar olhar':'Editar batida',12,81,147,state.play||!available?null:k('edit'+i+'a'));
      button(item,'▶  '+routines[i-1],165,81,147,state.play||!available
        ?null:k((state.saved===i?'custom':'play')+i+'0'),'primary');
    }
    if (!usb && !state.play && key!=='demo') {
      hit(pond,'Arrastar cabeça',271,96,148,126,k(key==='left'?'right':'left'),'ON_DRAG');
      if(twoAxes) hit(pond,'Arrastar asa',388,205,124,70,k(key==='up'?'down':'up'),'ON_DRAG');
    }
  }
  text(content,'IFBA Vitória da Conquista    /    Interface Homem-Máquina',24,665,12,c.muted);
  if(state.next) links.push([content,state.next,.75]);
  if(key==='sensor') hit(pond,'Simular interrupção de sinal',0,0,690,405,k('lost'),'ON_CLICK');
}

async function build() {
  await Promise.all([figma.loadFontAsync(regular),figma.loadFontAsync(bold)]);
  const page=figma.createPage();
  page.name='Pato Interativo';
  await figma.setCurrentPageAsync(page);
  states.forEach(drawScreen);
  for(const [node,key,delay,event] of links){
    const trigger=delay?{type:'AFTER_TIMEOUT',timeout:delay}:{type:event||'ON_CLICK'};
    const action={type:'NODE',destinationId:frames.get(key).id,navigation:'NAVIGATE',transition:null,preserveScrollPosition:false};
    await node.setReactionsAsync([{trigger,actions:[action]}]);
  }
  page.flowStartingPoints=[2,3].map(phase=>({nodeId:frames.get(phase+'/home').id,name:'Etapa '+phase}));
  page.selection=[frames.get('2/home')];
  figma.viewport.scrollAndZoomIntoView(page.selection);
}

build().then(()=>figma.closePlugin('Protótipo criado. Use Apresentar e escolha Etapa 2 ou Etapa 3.'))
  .catch(error=>figma.closePlugin('Falha ao criar protótipo: '+error.message));
