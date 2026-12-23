package shy.rack;

/** The LCD follows the blocks that actually reached AudioTrack. A gesture can
 * change direction several times before the first changed block is heard.
 * One writer, one reader, no PCM, object references or per-frame allocations. */
final class ScreenPath {
    private static final int SIZE=256, MASK=SIZE-1;
    private final long[] frame=new long[SIZE];
    private final double[] origin=new double[SIZE], slope=new double[SIZE];
    private final int[] in=new int[SIZE], out=new int[SIZE], count=new int[SIZE];
    private volatile long published;
    private volatile long floor;

    void clear(){floor=published;}

    void add(long first,int frames,double ms,double perFrame,int a,int b){
        if(frames<=0)return;
        long n=published;
        int k=(int)n&MASK;
        frame[k]=first;count[k]=frames;origin[k]=ms;slope[k]=perFrame;
        in[k]=a;out[k]=b;
        published=n+1;
    }

    static double source(int start,int a,int b,long offset,int hz){
        if(a<0||b<=a)return start+offset*1000d/hz;
        long len=Math.round((b-a)*hz/1000d);
        long first=Math.round((start-a)*hz/1000d);
        return a+((first+offset)%len)*1000d/hz;
    }

    // Resolve one deadline to the corresponding submitted audio block.
    // A negative trim can also look back through a CUE or a loop wrap.
    int at(long heard,int hz,int offsetMs){
        long n=published,low=Math.max(floor,n-SIZE+1);
        if(n<=low)return -1;
        int newest=(int)(n-1)&MASK;
        long last=frame[newest]+count[newest]-1;
        long target=Math.min(last,Math.max(0,heard+Math.round(offsetMs*hz/1000d)));
        for(long i=n-1;i>=low;i--){
            int k=(int)i&MASK;
            long offset=target-frame[k];
            if(offset<0)continue;
            if(offset>=count[k])return -1;
            double x=origin[k]+offset*slope[k];
            int ms=(int)Math.floor(Jog.wrap(x,in[k],out[k]));
            if(floor>i||published-i>=SIZE)return -1;
            return Math.max(0,ms);
        }
        return -1;
    }
}
