import zipfile,glob,hashlib,struct,re,os,json,collections
U16=lambda b,p:struct.unpack_from('<H',b,p)[0]; U32=lambda b,p:struct.unpack_from('<I',b,p)[0]
def axml(b):
 s=[]; nodes=[]; p=8
 while p+8<=len(b):
  t,h,n=struct.unpack_from('<HHI',b,p)
  if n<8 or p+n>len(b):break
  if t==1:
   count,style,flags,off,so=struct.unpack_from('<IIIII',b,p+8)
   for i in range(count):
    q=p+off+U32(b,p+h+4*i)
    if flags&256:
     q+=2 if b[q]&128 else 1; ln=b[q];q+=1
     if ln&128:ln=((ln&127)<<8)|b[q];q+=1
     s.append(b[q:q+ln].decode('utf8','replace'))
    else:
     ln=U16(b,q);q+=2
     if ln&32768:ln=((ln&32767)<<16)|U16(b,q);q+=2
     s.append(b[q:q+ln*2].decode('utf-16le','replace'))
  if t==0x102:
   get=lambda i:s[i] if i<len(s) else ''
   name=get(U32(b,p+20)); start,size,num=struct.unpack_from('<HHH',b,p+24); a={}
   for i in range(num):
    q=p+16+start+i*size; ns,k,raw=struct.unpack_from('<III',b,q);typ=b[q+15]; val=U32(b,q+16)
    a[get(k)]=get(raw) if raw!=0xffffffff else get(val) if typ==3 else val
   nodes.append((name,a))
  p+=n
 return nodes
patterns={'IJKPlayer':r'ijkplayer|ijkmedia|ijkffmpeg|tv/danmaku/ijk','FFmpeg':r'ffmpeg|libavcodec|libavformat','AndroidX':r'Landroidx/','Room':r'Landroidx/room/','DataStore':r'Landroidx/datastore/','ExoPlayer/Media3':r'L(?:androidx/media3|com/google/android/exoplayer2)/','Cast':r'Lcom/google/android/gms/cast/','Retrofit':r'Lretrofit2/','OkHttp':r'Lokhttp3/','EPG':r'(?i)epg','VOD':r'(?i)vod','Subtitles':r'(?i)subtitle','History':r'(?i)history','Sports':r'(?i)sport','Replay':r'(?i)replay','Search':r'(?i)search','Live':r'(?i)live','Movies':r'(?i)movie','Series':r'(?i)series'}
rows=[]
for f in sorted(glob.glob('/mnt/data/*.apk')):
 if not zipfile.is_zipfile(f):
  rows.append(dict(file=os.path.basename(f),error="No es ZIP/APK legible",sha256=hashlib.file_digest(open(f,"rb"),"sha256").hexdigest()));continue
 with zipfile.ZipFile(f) as z:
  names=z.namelist(); nodes=axml(z.read('AndroidManifest.xml')); m=nodes[0][1]; sdk=next((a for n,a in nodes if n=='uses-sdk'),{}); acts=[a.get('name','') for n,a in nodes if n=='activity']; cats=[a.get('name','') for n,a in nodes if n=='category']; perms=[a.get('name','') for n,a in nodes if n=='uses-permission']; dex=[n for n in names if re.fullmatch(r'classes\d*\.dex',n)]; libs=[n for n in names if n.startswith('lib/') and n.endswith('.so')]; strings=[]
  for d in dex:
   b=z.read(d); count,off=struct.unpack_from('<II',b,56); tc,to=struct.unpack_from('<II',b,64)
   for i in range(tc):
    idx=U32(b,to+4*i); q=U32(b,off+4*idx)
    while b[q]&128:q+=1
    q+=1; end=b.find(b'\0',q); strings.append(b[q:end].decode('utf8','replace'))
  hay=names+strings
  signals={k:sum(bool(re.search(v,x)) for x in hay) for k,v in patterns.items()}
  rows.append(dict(file=os.path.basename(f),sha256=hashlib.file_digest(open(f,'rb'),'sha256').hexdigest(),size=os.stat(f).st_size,package=m.get('package'),version=m.get('versionName'),code=m.get('versionCode'),min=sdk.get('minSdkVersion'),target=sdk.get('targetSdkVersion'),dex=len(dex),abis=sorted(set(n.split('/')[1] for n in libs)),native=sorted(set(n.split('/')[-1] for n in libs)),activities=len(acts),leanback='android.intent.category.LEANBACK_LAUNCHER' in cats,permissions=perms,layout_count=sum(n.startswith('res/layout') for n in names),resource_count=sum(n.startswith('res/') for n in names),signals=signals))
print(json.dumps(rows,indent=2,ensure_ascii=False))
