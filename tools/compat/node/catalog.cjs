'use strict';
function catalog() {
  return {format:'UniversalTV-Extension',schema:1,id:'demo.node',name:'Node fixture',rights:'Public technical sample',producer:'node',version:1,dependencies:{},entries:[{id:'sample',title:'Public sample MP4',category:'movies',urls:['https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4']}]};
}
module.exports=catalog;
if(require.main===module) console.log(JSON.stringify(catalog()));
