package shy.rack;

/** UI thread only. Keep the line that was visible at touch time, even if
 * another frame has been drawn for a future refresh. Times are monotonic. */
final class DisplayFrames {
    static final int MAX_MS=26,TRIM_MS=80;
    static int offset(int presentationMs,int trimMs){
        return Jog.clamp(presentationMs,0,MAX_MS)+Jog.clamp(trimMs,-TRIM_MS,TRIM_MS);
    }
    static final long MS=1000000L;
    private final long[] due=new long[16];
    private final int[] point=new int[16];
    private int count,next;

    // Android 13+ reports when this frame is expected on the panel. Ignore
    // missed/stale timelines. Older releases use one display refresh.
    static int lead(long now,long presentation,int fallback){
        long wait=presentation-now;
        if(wait<=0||wait>50000000L)return Jog.clamp(fallback,0,MAX_MS);
        return Math.min(MAX_MS,(int)((wait+MS/2)/MS));
    }
    static int forward(int position,int ms,int start,int end,int duration){
        if(position<0||duration<=0||ms<=0)return position;
        if(end>start&&start>=0&&position>=start&&position<end)
            return start+(position-start+ms)%(end-start);
        return (int)Math.min(duration-1L,(long)position+ms);
    }
    void clear(){count=next=0;}
    void record(long when,int pos){
        due[next]=when;point[next]=pos;next=(next+1)&15;
        if(count<16)count++;
    }
    int visible(long touch){
        for(int i=1;i<=count;i++){
            int k=(next-i)&15;
            long age=touch-due[k];
            if(age>=0)return age<60*MS?point[k]:-1;
        }
        return -1;
    }
}
