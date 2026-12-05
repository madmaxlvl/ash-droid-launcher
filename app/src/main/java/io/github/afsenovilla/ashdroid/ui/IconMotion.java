package io.github.afsenovilla.ashdroid.ui;

/** Bounded presentation transforms. Time never changes a menu's layout or game input. */
public final class IconMotion {
    public float x,y,rotation,scale=1,flare;

    public IconMotion sample(String id,long time,float amount) {
        x=y=rotation=flare=0;scale=1;
        if(time<=0||amount<=0)return this;
        float phase=(time%4200)/4200f;
        float wave=(float)Math.sin(phase*Math.PI*2);
        switch(id) {
            case "POKEMON": {
                // Two closed-ball wobbles, followed by a quiet rest.
                float t=(time%4200)/1700f;
                float wobble=t<1?(float)(Math.sin(t*Math.PI*4)*Math.sin(t*Math.PI)):0;
                rotation=wobble*15;y=-Math.abs(wobble)*.025f;
                break;
            }
            case "FIGHT": {
                float t=(time%3000)/1000f;
                float hit=t<1?(float)Math.sin(t*Math.PI):0;
                rotation=-hit*7;scale=1+hit*.075f;
                flare=t>.3f&&t<.8f?(float)Math.sin((t-.3f)*Math.PI/.5f):0;
                break;
            }
            case "RUN": {
                float stride=(time%1700)/1700f;
                float hop=Math.max(0,(float)Math.sin(stride*Math.PI*4));
                x=wave*.025f;y=-hop*.055f;rotation=-hop*8;flare=hop*.75f;
                break;
            }
            case "BAG":rotation=wave*5;y=-Math.abs(wave)*.025f;break;
            case "POKEDEX":rotation=wave*2;flare=(float)Math.pow(Math.max(0,wave),4);break;
            case "APP_OPTIONS":case "OPTIONS":rotation=wave*5;break;
            case "GAME_OPTIONS":rotation=wave*9;break;
            case "SAVE":y=-Math.max(0,wave)*.045f;flare=Math.max(0,wave);break;
            case "QUESTS":rotation=-wave*3;flare=Math.max(0,wave)*.65f;break;
            case "INFO":scale=1+Math.max(0,wave)*.045f;flare=Math.max(0,wave)*.4f;break;
            case "PLAYER":rotation=wave*3;flare=Math.max(0,wave)*.6f;break;
            default:y=-Math.abs(wave)*.02f;rotation=wave*2;
        }
        x*=amount;y*=amount;rotation*=amount;scale=1+(scale-1)*amount;flare*=amount;
        return this;
    }
}
