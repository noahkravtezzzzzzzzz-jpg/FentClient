package fentclient;

/**
 * Extra sculpted geometry for the photo-inspired cast. Shapes are deliberately
 * faceted rather than pixel-textured: the renderer shades each polygonal side.
 */
public final class SculptedCharacters {
    private SculptedCharacters() {}

    private static float[] r(float y, float x, float z) { return new float[] { y, x, z }; }
    private static int mix(int a, int b, float t) {
        int rr=(int)(((a>>16)&255)*(1-t)+((b>>16)&255)*t);
        int gg=(int)(((a>>8)&255)*(1-t)+((b>>8)&255)*t);
        int bb=(int)((a&255)*(1-t)+(b&255)*t);
        return (rr<<16)|(gg<<8)|bb;
    }

    public static void handBody(Shapes s, int skin) {
        int light=mix(skin,0xFFF0D9,0.28f), shadow=mix(skin,0x54352F,0.34f);
        // Broad palm, with a raised heel and softly tapered wrist.
        s.loft(0,0,shadow,r(-1,2.4f,2),r(1,5.4f,3.2f),r(4,7.4f,4.3f),r(7,7.8f,4.4f),r(9,6.1f,3.2f));
        s.loft(0,-0.2f,skin,r(0,2.8f,2.3f),r(2,5.8f,3.5f),r(5,7.1f,4.1f),r(7.5f,6.6f,3.6f),r(9,4.8f,2.7f));
        // Five independently moving finger-limbs; each has a separate phase,
        // knuckle joints, nail plate and a warm highlight ridge.
        long now=System.currentTimeMillis();
        for(int i=0;i<4;i++) {
            float x=(i-1.5f)*3.05f;
            float wave=(float)Math.sin(now/210.0+i*1.35)*0.72f;
            float len=7.3f+(i==1?1.8f:i==2?1.2f:0);
            s.loft(x, -1.5f+wave, shadow,
                r(7.0f,1.42f,1.35f),r(9.0f,1.22f,1.18f),
                r(12.0f+len*0.35f,0.94f,0.92f),r(15.5f+len*0.35f,0.62f,0.65f));
            s.loft(x, -1.8f+wave, skin,
                r(7.1f,1.16f,1.13f),r(9.1f,1.03f,1.0f),
                r(12.0f+len*0.35f,0.78f,0.78f),r(15.3f+len*0.35f,0.48f,0.52f));
            s.ball(x,11.2f+len*0.35f,-2.0f+wave,0.73f,0.72f,0.58f,light);
            s.loft(x,-2.15f+wave,0xDDAF9B,
                r(14.4f+len*0.35f,0.42f,0.16f),r(15.0f+len*0.35f,0.36f,0.13f));
            s.ball(x,8.8f,-3.05f+wave,0.42f,0.34f,0.22f,light);
        }
        // Thumb is splayed outward and animated on its own.
        float thumb=(float)Math.sin(now/260.0)*0.8f;
        s.loft(-7.0f,-0.4f+thumb,shadow,r(4.2f,1.6f,1.45f),r(6.4f,1.35f,1.25f),r(9.2f,0.95f,0.9f),r(11.0f,0.6f,0.62f));
        s.loft(-7.0f,-0.7f+thumb,skin,r(4.5f,1.25f,1.15f),r(6.5f,1.05f,1.0f),r(9.1f,0.72f,0.7f),r(10.8f,0.46f,0.5f));
        // Palm creases and tendon highlights.
        s.box(-4.7f,4.0f,-4.18f,4.7f,4.22f,-4.02f,shadow);
        s.box(-3.8f,5.8f,-4.12f,3.8f,6.0f,-3.98f,light);
        s.ball(0,2.3f,-3.8f,1.3f,0.55f,0.28f,light);
    }

    public static void head(Shapes s) {
        Config.Look look=Config.get().look;
        switch(look) {
            case CURLY -> curly(s);
            case SHAGGY -> shaggy(s);
            case GLASSES -> glasses(s);
            case FROG -> frog(s);
            case CAT -> cat(s,0xB9A18A);
            case FOX -> cat(s,0xD87532);
            case PANDA -> panda(s);
            case AXOLOTL -> axolotl(s);
            case DRAGON -> dragon(s);
            case ROBOT -> robot(s);
            case PENGUIN -> penguin(s);
            case MUSHROOM -> mushroom(s);
            default -> { }
        }
    }

    private static void curly(Shapes s) {
        int[] palette={0x30201C,0x4B2E27,0x684438,0x805B49,0x241B1A};
        for(int row=0;row<3;row++) for(int i=-3;i<=3;i++) {
            float x=i*1.65f, y=-8.1f+row*1.5f+(Math.abs(i)%2)*0.35f;
            s.ball(x,y,0.15f,1.55f,1.5f,1.65f,palette[(i+row+8)%palette.length]);
        }
        for(int side=-1;side<=1;side+=2) for(int i=0;i<4;i++)
            s.ball(side*(4.1f+i*0.18f),-4.4f+i*1.35f,0.15f,1.45f,1.55f,1.35f,palette[(i+side+5)%palette.length]);
        // Fine curl highlights create depth between the larger locks.
        for(int i=-2;i<=2;i++) s.ball(i*2.0f,-9.0f,-1.45f,0.48f,0.72f,0.38f,0xA17A62);
        s.box(-4.9f,0.0f,-1.0f,4.9f,0.65f,0.8f,0x6E5146); // cardigan collar hint
    }

    private static void shaggy(Shapes s) {
        int[] shades={0x6E5140,0x8B6B56,0x49372E,0xA18168,0x342923};
        for(int i=0;i<15;i++) {
            float x=-4.5f+(i%5)*2.25f, y=-8.8f+(i/5)*1.7f;
            s.loft(x,0.1f,shades[i%shades.length],
                r(y-1.3f,0.45f,0.55f),r(y,1.0f,1.05f),r(y+2.3f,0.78f,0.82f));
        }
        for(int side=-1;side<=1;side+=2) {
            s.loft(side*4.2f,0.3f,0x49372E,r(-5.8f,1.1f,1.0f),r(-2.2f,1.3f,1.0f),r(1.5f,0.7f,0.8f));
        }
    }

    private static void glasses(Shapes s) {
        int frame=0x171923, shine=0x91CDE8;
        for(int side=-1;side<=1;side+=2) {
            float x=side*2.05f;
            s.loft(x,-4.85f,frame,r(-6.0f,1.75f,0.3f),r(-3.3f,1.75f,0.3f),r(-3.0f,1.45f,0.3f));
            s.box(x-1.7f,-5.9f,-5.25f,x+1.7f,-5.45f,-5.0f,frame);
            s.box(x-1.55f,-5.45f,-5.28f,x-1.05f,-4.95f,-5.1f,shine);
        }
        s.box(-0.55f,-5.1f,-5.15f,0.55f,-4.7f,-4.95f,frame);
        // Separate layered hair fringe.
        for(int i=-2;i<=2;i++) s.loft(i*1.45f,-0.2f,0x211D1D,r(-9.0f,0.45f,0.5f),r(-7.1f,0.7f,0.72f),r(-5.8f,0.4f,0.48f));
        for(int i=-5;i<=5;i++) {
            float x=i*0.72f, y=3.0f+(i*i)*0.035f;
            s.ball(x,y,-4.0f,0.22f,0.25f,0.22f,0xC7CDD4);
        }
    }

    private static void frog(Shapes s) {
        for(int side=-1;side<=1;side+=2) {
            s.ball(side*3.0f,-8.0f,-2.0f,2.05f,2.25f,1.8f,0x77C957);
            s.ball(side*3.0f,-8.0f,-3.45f,1.05f,1.2f,0.7f,0xF4EFCF);
            s.ball(side*3.0f,-8.0f,-4.05f,0.5f,0.62f,0.35f,0x1E2823);
        }
        s.loft(0,-4.4f,0x5DAD42,r(-2.0f,1.0f,0.55f),r(-1.0f,1.45f,0.7f),r(0.0f,1.0f,0.55f));
        s.box(-2.0f,-0.4f,-4.5f,2.0f,-0.05f,-4.2f,0x345B37);
    }

    private static void cat(Shapes s,int fur) {
        for(int side=-1;side<=1;side+=2) {
            s.loft(side*3.4f,0,fur,r(-12.2f,0.35f,0.45f),r(-9.1f,1.55f,1.2f),r(-6.2f,1.65f,1.1f));
            s.loft(side*2.2f,-0.5f,mix(fur,0xE7A0A8,0.35f),r(-10.8f,0.2f,0.25f),r(-8.5f,0.95f,0.65f));
            s.ball(side*2.0f,-4.5f,-4.6f,0.55f,0.8f,0.35f,0xB9D98B);
            s.ball(side*2.0f,-4.5f,-4.95f,0.18f,0.65f,0.16f,0x202020);
        }
        s.ball(0,-1.4f,-4.8f,1.0f,0.75f,0.7f,mix(fur,0xF5D7C8,0.45f));
        for(int side=-1;side<=1;side+=2) for(int i=0;i<3;i++)
            s.box(side*1.0f,-1.0f+i*0.5f,-5.2f,side*(4.5f+i*0.2f),-0.85f+i*0.5f,-5.1f,0xE9DED0);
    }

    private static void panda(Shapes s) {
        for(int side=-1;side<=1;side+=2) {
            s.ball(side*3.3f,-7.6f,-1.0f,1.9f,2.0f,1.3f,0x25252B);
            s.ball(side*2.0f,-4.7f,-4.0f,1.45f,1.8f,0.55f,0x25252B);
            s.ball(side*2.0f,-4.7f,-4.6f,0.72f,0.95f,0.3f,0xE8C9A8);
            s.ball(side*2.0f,-4.7f,-4.9f,0.2f,0.72f,0.18f,0x151515);
        }
        s.ball(0,-1.5f,-4.6f,1.1f,0.8f,0.65f,0x25252B);
    }

    private static void axolotl(Shapes s) {
        for(int side=-1;side<=1;side+=2) for(int i=0;i<3;i++) {
            float x=side*(5.0f+i*0.65f), y=-5.0f+i*1.7f;
            s.loft(x,-0.2f,0xE78FA9,r(y-1.3f,0.25f,0.3f),r(y,0.75f,0.65f),r(y+1.3f,0.18f,0.2f));
            s.ball(x,y,-0.75f,0.3f,0.55f,0.25f,0xF8C1CD);
        }
        for(int side=-1;side<=1;side+=2) s.ball(side*2.1f,-4.8f,-4.7f,0.48f,0.5f,0.3f,0x34212A);
        s.ball(0,-1.4f,-4.5f,1.0f,0.55f,0.5f,0xD87591);
    }

    private static void dragon(Shapes s) {
        for(int side=-1;side<=1;side+=2) {
            s.loft(side*3.1f,-0.4f,0x3D765A,r(-12.5f,0.25f,0.3f),r(-8.5f,1.25f,1.1f),r(-6.2f,1.1f,0.9f));
            s.ball(side*2.0f,-4.6f,-4.7f,0.55f,0.62f,0.35f,0xF1C65A);
            s.ball(side*2.0f,-4.6f,-5.0f,0.2f,0.4f,0.2f,0x202020);
        }
        for(int i=-2;i<=2;i++) s.loft(i*1.7f,0.4f,0xA6CBA1,r(-9.5f,0.45f,0.55f),r(-7.0f,0.7f,0.7f),r(-4.5f,0.35f,0.45f));
        s.loft(0,-4.2f,0x477D5E,r(-2.4f,0.8f,0.6f),r(-1.0f,1.4f,0.8f),r(0,0.7f,0.5f));
    }

    private static void robot(Shapes s) {
        s.loft(0,0,0x5E6C7D,r(-10.0f,3.0f,2.4f),r(-8.0f,5.0f,4.0f),r(-2.0f,5.0f,4.0f),r(0,3.0f,2.4f));
        s.box(-3.4f,-6.1f,-4.5f,3.4f,-3.2f,-4.0f,0x202B3B);
        for(int side=-1;side<=1;side+=2) {
            s.ball(side*2.0f,-4.7f,-4.8f,0.72f,0.75f,0.3f,side<0?0x44D9FF:0xFF5B9A);
            s.box(side*4.9f,-6.4f,-1.0f,side*4.0f,-2.5f,1.0f,0x9AA9B8);
        }
        for(int i=-2;i<=2;i++) s.box(i*1.1f-0.25f,-1.7f,-4.2f,i*1.1f+0.25f,-0.9f,-4.0f,0xC6D3DE);
    }

    private static void penguin(Shapes s) {
        s.loft(0,0,0x252D39,r(-10.5f,2.5f,2.5f),r(-8.0f,4.8f,4.3f),r(-2.0f,4.8f,4.2f),r(0,3.4f,3.0f));
        s.ball(0,-2.2f,-4.0f,2.7f,2.8f,0.65f,0xF5F2E9);
        s.loft(0,-4.8f,0xE9A43C,r(-2.5f,0.5f,0.35f),r(-1.2f,1.25f,0.7f),r(-0.2f,0.5f,0.3f));
        for(int side=-1;side<=1;side+=2) s.ball(side*1.9f,-5.0f,-4.6f,0.35f,0.4f,0.25f,0x17191E);
    }

    private static void mushroom(Shapes s) {
        s.loft(0,0,0xE9D8BE,r(-4.0f,2.3f,2.2f),r(-1.0f,3.0f,2.6f),r(0.8f,2.4f,2.1f));
        s.loft(0,0,0xB8A18C,r(-12.0f,0.2f,0.2f),r(-10.5f,2.2f,2.0f),r(-8.0f,4.2f,3.8f),r(-6.7f,5.3f,4.4f),r(-5.8f,4.0f,3.2f));
        s.loft(0,0,0xB44C53,r(-8.0f,0.1f,0.1f),r(-6.9f,5.2f,4.3f),r(-6.0f,4.2f,3.4f));
        for(int i=-2;i<=2;i++) s.ball(i*1.7f,-7.0f,-2.5f,0.65f,0.42f,0.3f,0xF6E8D4);
        for(int side=-1;side<=1;side+=2) s.ball(side*1.1f,-1.6f,-2.5f,0.22f,0.32f,0.2f,0x302B2B);
    }
}
