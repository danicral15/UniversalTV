package com.universaltv.app;

import java.util.*;

/** Local synthetic federation. No third-party service credentials, calls or commercial titles. */
final class DemoCatalog {
    static final int SIZE=1200;
    static final String[] PROVIDERS={"Simulado Cine","Simulado Series","Simulado Animación"};
    private static final String[] CATS={"movies","series","anime"};
    private static final String[] LABELS={"Película","Serie","Anime"};
    private static final String[] CLIPS={"Big Buck Bunny","Spring","Tears of Steel"};
    private static final String[][] URLS={
        {"https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"},
        {"https://upload.wikimedia.org/wikipedia/commons/a/a5/Spring_-_Blender_Open_Movie.webm"},
        {"https://media.xiph.org/tearsofsteel/tears_of_steel_1080p.webm","https://upload.wikimedia.org/wikipedia/commons/c/cb/Tears_of_Steel_1080p.webm"}
    };
    private static final String[] CREDIT={
        "© Blender Foundation · CC BY 3.0 https://creativecommons.org/licenses/by/3.0/ · Big Buck Bunny",
        "© Andy Goralczyk / Blender Foundation · CC BY 4.0 https://creativecommons.org/licenses/by/4.0/ · Spring",
        "© Blender Foundation · CC BY 3.0 https://creativecommons.org/licenses/by/3.0/ · Tears of Steel"
    };
    static boolean isDemo(Catalog.Entry e){return e.id().startsWith("demo:");}
    static List<Catalog.Entry> offers(){
        List<Catalog.Entry> out=new ArrayList<>();
        for(int i=0;i<SIZE;i++){
            int cat=i%3,clip=(i/3)%3;
            String id="demo:"+i,title=String.format(Locale.ROOT,"DEMO · %s %04d",LABELS[cat],i+1);
            String desc="Ficha ficticia para prueba de catálogo. El vídeo real de demostración es "+CLIPS[clip]+". No es un título comercial ni una emisión de una plataforma real.";
            for(int n=0;n<2;n++){
                String provider=PROVIDERS[(i+n)%3];
                out.add(new Catalog.Entry(title,CATS[cat],desc,"media",Collections.singletonList(URLS[clip][n%URLS[clip].length]),id,"","",provider,CREDIT[clip]));
            }
        }
        return out;
    }
    private static final List<Catalog.Entry> ALL=Collections.unmodifiableList(Catalog.combine(offers()));
    static List<Catalog.Entry> entries(){return ALL;}
    static List<StreamResolver.Candidate> sources(Catalog.Entry e){
        List<StreamResolver.Candidate> out=new ArrayList<>();
        if(!isDemo(e)||!e.id().matches("demo:[0-9]{1,4}"))return out;
        int i=Integer.parseInt(e.id().substring(5));if(i>=SIZE)return out;
        int clip=(i/3)%3;
        for(int n=0;n<2;n++)out.add(new StreamResolver.Candidate(URLS[clip][n%URLS[clip].length],PROVIDERS[(i+n)%3],"Vídeo de prueba · "+CLIPS[clip]));
        return out;
    }
}
