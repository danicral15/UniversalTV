package com.universaltv.app;
import org.json.*;
import java.net.URI;
import java.util.*;
/** Public PeerTube REST data. Only user-approved instances; no auth bypass. */
final class PeerTubeProvider {
    static String base(String url){URI u=URI.create(url);if(!Catalog.valid(url)||u.getQuery()!=null||u.getFragment()!=null||!(u.getPath().isEmpty()||u.getPath().equals("/")))throw new IllegalArgumentException("Se requiere el origen HTTPS de una instancia");return "https://"+u.getRawAuthority();}
    static String scope(String origin)throws Exception{return "peertube:"+ProviderEngine.hash(origin)+":";}
    static String raw(Catalog.Entry e,String origin)throws Exception{String prefix=scope(origin);return e.id().startsWith(prefix)?e.id().substring(prefix.length()):"";}
    static String image(String origin,String s){try{String u=URI.create(origin+"/").resolve(s).toString();return Catalog.valid(u)?u:"";}catch(Exception ex){return "";}}
    static List<Catalog.Entry> search(String origin,String query,String cat,int start,StreamResolver.Loader loader)throws Exception{
        String endpoint=origin+(query.isEmpty()?"/api/v1/videos?":"/api/v1/search/videos?search="+ProviderEngine.enc(query)+"&")+"count=25&start="+start+"&nsfw=false";
        JSONArray data=new JSONObject(loader.get(endpoint)).optJSONArray("data");List<Catalog.Entry> out=new ArrayList<>();if(data==null)return out;
        for(int i=0;i<data.length();i++){JSONObject o=data.optJSONObject(i);if(o==null||o.optBoolean("nsfw")||!publicVideo(o))continue;String uuid=o.optString("uuid"),title=o.optString("name");if(!uuid.matches("[0-9a-fA-F-]{36}")||title.isEmpty())continue;
            JSONObject license=o.optJSONObject("licence");String rights=license==null?"Licencia no declarada":license.optString("label","Licencia no declarada");
            JSONObject account=o.optJSONObject("account");String author=account==null?"":account.optString("displayName",account.optString("name"));
            out.add(new Catalog.Entry(title,cat,ProviderEngine.clean(o.optString("description")),"metadata",Collections.emptyList(),scope(origin)+uuid,image(origin,o.optString("thumbnailPath")),"","","PeerTube · "+author+" · "+rights+" · "+o.optString("url")));}
        return out;
    }
    static boolean publicVideo(JSONObject o){JSONObject privacy=o.optJSONObject("privacy");return privacy!=null&&privacy.optInt("id")==1&&!o.optBoolean("requiresAuth",false);}
    static List<StreamResolver.Candidate> streams(Catalog.Entry e,String origin,StreamResolver.Loader loader)throws Exception{
        String id=raw(e,origin);if(!id.matches("[0-9a-fA-F-]{36}"))return Collections.emptyList();JSONObject o=new JSONObject(loader.get(origin+"/api/v1/videos/"+id));if(!id.equalsIgnoreCase(o.optString("uuid"))||!publicVideo(o))return Collections.emptyList();
        List<StreamResolver.Candidate> out=new ArrayList<>();JSONArray hls=o.optJSONArray("streamingPlaylists"),files=o.optJSONArray("files");
        if(hls!=null)for(int i=0;i<hls.length();i++){JSONObject x=hls.optJSONObject(i);if(x!=null&&Catalog.valid(x.optString("playlistUrl")))out.add(new StreamResolver.Candidate(x.optString("playlistUrl"),"PeerTube","HLS"));}
        if(files!=null)for(int i=0;i<files.length();i++){JSONObject x=files.optJSONObject(i);if(x==null)continue;String u=x.optString("fileUrl");if(Catalog.valid(u)){JSONObject resolution=x.optJSONObject("resolution");out.add(new StreamResolver.Candidate(u,"PeerTube",resolution==null?"":resolution.optString("label")));}}
        return out;
    }
}
