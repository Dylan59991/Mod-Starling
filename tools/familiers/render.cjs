// Offline orthographic renderer. The same packed box UVs feed GeckoLib and the GUI.
const {crc32,deflateSync}=require('node:zlib');
function png(n,rgba) {
    const word=k=>{let b=Buffer.alloc(4);b.writeUInt32BE(k);return b;};
    const chunk=(type,payload)=>{
        let data=Buffer.concat([Buffer.from(type),payload]);
        return Buffer.concat([word(payload.length),data,word(crc32(data))]);
    };
    let rows=Buffer.alloc(n*(n*4+1));
    for(let i=0;i<n;i++)rgba.copy(rows,i*(n*4+1)+1,i*n*4,(i+1)*n*4);
    return Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
      chunk('IHDR',Buffer.concat([word(n),word(n),Buffer.from([8,6,0,0,0])])),
      chunk('IDAT',deflateSync(rows)),chunk('IEND',Buffer.alloc(0))]);
}
const chan=n=>Math.min(255,Math.max(0,Math.round(n)));
function shade(color,brightness) {
    return (chan((color>>16)*brightness)<<16)|(chan((color>>8&255)*brightness)<<8)|chan((color&255)*brightness);
}
function atlas({parts,id}){
    const rgba=Buffer.alloc(128*128*4);
    let u=0,v=0,row=0,seed=id+1;
    for(const {cube,color,pattern} of [...parts].sort((a,b)=>b.cube.size[2]+b.cube.size[1]-a.cube.size[2]-a.cube.size[1])){
        let [w,h,d]=cube.size;
        let width=(w+d)*2,height=h+d;
        if(u+width>128){u=0;v+=row;row=0;}
        if(v+height>128)throw Error('UV overflow '+id);
        cube.uv=[u,v];
        for(let y=0;y<height;y++)for(let x=0;x<width;x++){
            seed=(Math.imul(seed,1664525)+1013904223)>>>0;
            let value=.91+seed/4294967296*.18;
            if(y>=d) value*=1.08-(y-d)/h*.19;
            if(pattern==='spots' && seed%8===0) value*=.53;
            if(pattern==='stripes' && x%3===0 && y<height-1)value*=.49;
            rgba.writeUInt32BE(shade(color,value)*256+255,((y+v)*128+x+u)*4);
        }
        row=Math.max(row,height);u+=width;
    }
    return rgba;
}
function icon({parts,id,angle=.71},atlas) {
    const n=160,ang=angle,tilt=.245;
    const project=([x,y,z])=>{
        let depth=-x*Math.sin(ang)-z*Math.cos(ang);
        return [x*Math.cos(ang)-z*Math.sin(ang),depth*Math.sin(tilt)-y*Math.cos(tilt),depth*Math.cos(tilt)+y*Math.sin(tilt)];
    };
    const faces=[];
    for(const {cube:{origin:[x,y,z],size:[w,h,d],uv:[u,v]}} of parts){
        let face=(origin,du,dv,s,t,cols,rows,light)=>{
            const a=project(origin),b=project(du),c=project(dv);
            faces.push({a,b,c,s,t,cols,rows,light});
        };
        face([x,y+h,z],[w,0,0],[0,-h,0],u+d,v+d,w,h,1.02);
        face([x,y+h,z],[0,0,d],[0,-h,0],u,v+d,d,h,.78);
        face([x,y+h,z],[w,0,0],[0,0,d],u+d,v,w,d,1.19);
    }
    function bounds(i){
        const points=faces.flatMap(({a,b,c})=>[a[i],a[i]+b[i],a[i]+c[i],a[i]+b[i]+c[i]]);
        return [Math.min(...points),Math.max(...points)];
    }
    const [l,r]=bounds(0),[top,bottom]=bounds(1);
    const scale=(n-14)/Math.max(r-l,bottom-top);
    const rgba=Buffer.alloc(n*n*4),depth=new Float32Array(n*n).fill(-1000);
    for(const {a,b,c,s,t,cols,rows,light} of faces){
        const det=b[0]*c[1]-b[1]*c[0];
        let ox=(a[0]-(r+l)/2)*scale+n/2,oy=(a[1]-(top+bottom)/2)*scale+n/2;
        const span=(i,k)=>[k,k+scale*b[i],k+scale*c[i],k+scale*(b[i]+c[i])];
        const xx=span(0,ox), yy=span(1,oy);
        for(let y=Math.floor(Math.min(...yy));y<=Math.ceil(Math.max(...yy));y++)
          for(let x=Math.floor(Math.min(...xx));x<=Math.ceil(Math.max(...xx));x++){
            const du=(x+.5-ox)/scale,dv=(y+.5-oy)/scale;
            const u=(du*c[1]-dv*c[0])/det,v=(dv*b[0]-du*b[1])/det;
            if(u<0||u>=1||v<0||v>=1)continue;
            const z=a[2]+b[2]*u+c[2]*v,idx=y*n+x;
            if(z<depth[idx])continue;
            depth[idx]=z;
            const color=atlas.readUInt32BE(((t+Math.floor(v*rows))*128+s+Math.floor(u*cols))*4)>>>8;
            rgba.writeUInt32BE(shade(color,light)*256+255,idx*4);
          }
    }
    for(let i=n;i<n*n-n;i++){
        const neighbours=[depth[i-1],depth[i+1],depth[i-n],depth[i+n]];
        if(depth[i]<-500){
            if(Math.max(...neighbours)>-500)rgba.writeUInt32BE(0x291332ee,i*4);
        } else if(Math.max(...neighbours)-depth[i]>.7){
            rgba.writeUInt32BE(shade(rgba.readUInt32BE(i*4)>>>8,.59)*256+255,i*4);
        }
    }
    return png(n,rgba);
}
module.exports=mesh=>{
    const pixels=atlas(mesh);
    return {skin:png(128,pixels),portrait:icon(mesh,pixels)};
};
