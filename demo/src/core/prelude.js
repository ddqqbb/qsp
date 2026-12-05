'use strict';
const BASE='818f45542033c71b74905ec19d3df6ff2cfd80d1', OLD='2be1ce740dab4a32c1282a769e02ddb417fcee3a', VERSION='UI-DEMO-R02';
const CP=x=>JSON.parse(JSON.stringify(x));const rnd=(x,d=8)=>Number(Number(x).toFixed(d));const sum=(xs,f)=>xs.reduce((a,x)=>a+f(x),0);const timeText=()=>new Date().toLocaleString('sv-SE',{timeZone:'Asia/Shanghai'})+' +08:00';
