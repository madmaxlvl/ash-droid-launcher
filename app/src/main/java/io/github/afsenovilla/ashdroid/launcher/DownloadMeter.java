package io.github.afsenovilla.ashdroid.launcher;
import java.util.Locale;
/** Rate smoothing, retry-local timing, and honest fallback for chunked archives. */
final class DownloadMeter {
    private long previousTime, previousBytes, previousWork;
    private double speed, workSpeed;
    DownloadMeter(long now){previousTime=now;}
    String update(long now,long bytes,long total,long work,long workTotal){
        long delta=now-previousTime;
        if(delta>0){
            double instant=(bytes-previousBytes)*1000.0/delta;
            double w=(work-previousWork)*1000.0/delta;
            speed=speed==0?instant:0.75*speed+0.25*instant;
            workSpeed=workSpeed==0?w:0.75*workSpeed+0.25*w;
            previousBytes=bytes;previousWork=work;previousTime=now;
        }
        String rate=String.format(Locale.US,"%.1f MiB/s",Math.max(0,speed)/(1<<20));
        String amount=String.format(Locale.US,"%.1f MiB",bytes/(double)(1<<20));
        if(total>0)return String.format(Locale.US,"Downloading: %d%%\n%s / %.1f MiB\nSpeed: %s\nTime left: %s",percent(bytes,total),amount,total/(double)(1<<20),rate,eta(total-bytes,speed));
        if(workTotal>0)return String.format(Locale.US,"Downloading: ~%d%% (estimated)\n%s received\nSpeed: %s\nEstimated time left: %s",Math.min(99,percent(work,workTotal)),amount,rate,eta(workTotal-work,workSpeed));
        return "Downloading: total size unavailable\n"+amount+" received\nSpeed: "+rate+"\nTime left: unavailable";
    }
    static int percent(long done,long total){return total<=0?0:(int)Math.max(0,Math.min(100,100.0*done/total));}
    static String eta(long remaining,double rate){
        if(remaining<=0)return "0s";
        if(!(rate>0)||Double.isInfinite(rate))return "Calculating…";
        long s=(long)Math.ceil(remaining/rate);
        if(s>7*86400)return "More than 7 days";
        return s>=3600?String.format(Locale.US,"%dh %02dm",s/3600,(s%3600)/60):String.format(Locale.US,"%dm %02ds",s/60,s%60);
    }
}
