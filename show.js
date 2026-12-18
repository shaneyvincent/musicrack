'use strict';
const tabs=document.querySelectorAll('.tabs button');
const panels=document.querySelectorAll('.gallery article');
tabs.forEach((tab,i)=>tab.addEventListener('click',()=>{
  tabs.forEach((t,j)=>{t.setAttribute('aria-pressed',String(i===j));panels[j].hidden=i!==j});
}));
const reduce=matchMedia('(prefers-reduced-motion: reduce)');
const control=document.querySelector('.motion');
const bird=document.querySelector('.bird');
if (bird) {
  function replay(){
    bird.classList.remove('run');
    void bird.offsetWidth;
    bird.classList.add('run');
  }
  bird.addEventListener('click',replay);control.addEventListener('click',replay);
  reduce.addEventListener('change',()=>bird.classList.remove('run'));
  if (!reduce.matches) replay();
} else {
  const platter=document.querySelector('.vinyl'), wheel=document.querySelector('.wheel');
  const transport=document.querySelector('.transport');
  let running=!reduce.matches,drag=null,angle=0,last=0,raf=0,ignoreClick=false;
  function render(){platter.style.transform='rotate('+angle+'deg)'}
  function spin(t){
    if(last)angle=(angle+Math.min(50,t-last)*.026)%360;
    last=t;render();raf=requestAnimationFrame(spin);
  }
  function update(){
    cancelAnimationFrame(raf);last=0;
    if(running&&!drag&&!document.hidden)raf=requestAnimationFrame(spin);
    control.textContent=running?'Pause rotation':'Spin the wheel';
    const label=running?'Pause rotation':'Spin the wheel';
    transport.setAttribute('aria-label',label);
    wheel.setAttribute('aria-label',label+' or drag to turn');
  }
  const toggle=()=>{running=!running;update()};
  [control,transport].forEach(el=>el.addEventListener('click',toggle));
  wheel.addEventListener('click',e=>{if(!ignoreClick||!e.detail)toggle();ignoreClick=false});
  function theta(e){
    const r=wheel.getBoundingClientRect();
    return Math.atan2(e.clientY-r.top-r.height/2,e.clientX-r.left-r.width/2)*180/Math.PI;
  }
  wheel.addEventListener('pointerdown',e=>{
    if(drag||e.button!==0)return;
    ignoreClick=false;wheel.setPointerCapture(e.pointerId);
    drag={id:e.pointerId,theta:theta(e),x:e.clientX,y:e.clientY};update()
  });
  wheel.addEventListener('pointermove',e=>{
    if(!drag||e.pointerId!==drag.id)return;
    if(Math.hypot(e.clientX-drag.x,e.clientY-drag.y)>4)ignoreClick=true;
    const next=theta(e);angle+=next-drag.theta;drag.theta=next;render()
  });
  wheel.addEventListener('lostpointercapture',()=>{drag=null;update()});
  wheel.addEventListener('keydown',e=>{
    if(['ArrowLeft','ArrowRight'].includes(e.key)){e.preventDefault();angle+=e.key==='ArrowLeft'?-15:15;render()}
  });
  reduce.addEventListener('change',()=>{running=!reduce.matches;update()});
  document.addEventListener('visibilitychange',update);
  update();
}
