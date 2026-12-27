package fentclient;

/** Independent silhouettes for the sculpted species. Coordinates are model pixels. */
public final class SpeciesGeometry {
 private SpeciesGeometry() {}
 private static float[] r(float y,float x,float z){return new float[]{y,x,z};}

 public static void head(Shapes s,Config.Look l){
  int c=switch(l){case FROG->0x69B94B;case CAT->0xB9A18A;case FOX->0xD87532;case PANDA->0xF1EEE5;case AXOLOTL->0xE78FA9;case DRAGON->0x477D5E;case ROBOT->0x7C8998;case PENGUIN->0x252D39;case MUSHROOM->0xE9D8BE;default->0xD99A72;};
  switch(l){
   case FROG->{s.loft(0,0,c,r(-8,2.8f,2.5f),r(-6,5.5f,4.7f),r(-3,6.4f,5.2f),r(0,5.2f,4.4f));for(int side:new int[]{-1,1}){s.ball(side*3,-8,-2,2,2.2f,1.8f,0x77C957);s.ball(side*3,-8,-3.5f,1,1.2f,.7f,0xF4EFCF);s.ball(side*3,-8,-4,.5f,.6f,.35f,0x1E2823);}s.box(-2,-.4f,-4.5f,2,-.05f,-4.2f,0x345B37);}
   case CAT,FOX->{s.loft(0,0,c,r(-9,2.2f,2),r(-7,4.4f,3.8f),r(-3,4.9f,4.1f),r(0,3.8f,3.3f));for(int side:new int[]{-1,1}){s.loft(side*3.3f,0,c,r(-12,.3f,.4f),r(-9,1.5f,1.1f),r(-6,1.6f,1));s.ball(side*2,-4.5f,-4.6f,.55f,.8f,.35f,0xB9D98B);}s.ball(0,-1.4f,-4.8f,1,.75f,.7f,l==Config.Look.CAT?0xF5D7C8:0xF3D8B2);}
   case PANDA->{s.loft(0,0,c,r(-9,3,2.8f),r(-7,5.1f,4.5f),r(-3,5.5f,4.8f),r(0,4.8f,4.2f));for(int side:new int[]{-1,1}){s.ball(side*3.3f,-7.6f,-1,1.9f,2,1.3f,0x25252B);s.ball(side*2,-4.7f,-4.4f,1.4f,1.8f,.5f,0x25252B);}}
   case AXOLOTL->{s.loft(0,0,c,r(-8,2.4f,2.2f),r(-6,4.5f,3.7f),r(-3,4.8f,3.8f),r(0,3.9f,3.2f));for(int side:new int[]{-1,1})for(int i=0;i<3;i++)s.loft(side*(5+i*.6f),-.2f,0xE78FA9,r(-7+i,.2f,.25f),r(-5+i,.75f,.65f),r(-3+i,.15f,.2f));}
   case DRAGON->{s.loft(0,0,c,r(-9,2.2f,2.1f),r(-7,4.3f,3.8f),r(-3,4.9f,4),r(0,3.8f,3.1f));for(int side:new int[]{-1,1})s.loft(side*3.2f,0,0xA6CBA1,r(-12,.2f,.2f),r(-9,1.2f,1),r(-6,1,.8f));for(int i=-2;i<=2;i++)s.loft(i*1.7f,.4f,0xA6CBA1,r(-9.5f,.45f,.55f),r(-7,.7f,.7f),r(-4.5f,.35f,.45f));}
   case ROBOT->{s.box(-5,-9,-4.5f,5,0,4.5f,c);s.box(-3.4f,-6.1f,-4.5f,3.4f,-3.2f,-4,0x202B3B);for(int side:new int[]{-1,1})s.ball(side*2,-4.7f,-4.8f,.72f,.75f,.3f,side<0?0x44D9FF:0xFF5B9A);}
   case PENGUIN->{s.loft(0,0,c,r(-8,2.7f,2.5f),r(-6,5.1f,4.4f),r(-2,5.2f,4.5f),r(0,3.8f,3.4f));s.ball(0,-2.2f,-4,2.7f,2.8f,.65f,0xF5F2E9);s.loft(0,-4.8f,0xE9A43C,r(-2.5f,.5f,.35f),r(-1.2f,1.25f,.7f),r(-.2f,.5f,.3f));}
   case MUSHROOM->{s.loft(0,0,c,r(-4,2.3f,2.2f),r(-1,3,2.6f),r(.8f,2.4f,2.1f));s.loft(0,0,0xB44C53,r(-12,.2f,.2f),r(-10.5f,2.2f,2),r(-8,4.2f,3.8f),r(-6.7f,5.3f,4.4f));for(int i=-2;i<=2;i++)s.ball(i*1.7f,-7,-2.5f,.65f,.42f,.3f,0xF6E8D4);}
   case CURLY,SHAGGY,GLASSES->{s.loft(0,0,c,r(-9,2.6f,2.6f),r(-7.6f,4.4f,4.2f),r(-4,4.8f,4.5f),r(-1.5f,4.6f,4.4f),r(.8f,3,3));}
   default->{}
  }
 }

 public static void body(Shapes s,Config.Look l){
  switch(l){
   case CURLY -> {s.loft(0,0,0x6E5146,r(0,2.4f,1.8f),r(2,4.8f,2.8f),r(7,4.5f,2.7f),r(11,4,2.4f),r(12,2.8f,2));s.box(-4.5f,1,-3,4.5f,10,-2.6f,0x8A5C49);s.box(-.5f,1,-3.4f,.5f,9,-3,0xE0C7A9);}
   case SHAGGY -> {s.loft(0,0,0x6D5545,r(0,2,1.8f),r(2,3.6f,2.4f),r(8,3.3f,2.3f),r(12,2.7f,1.9f));for(int i=0;i<5;i++)s.loft(-2.4f+i*1.2f,-2.25f,i%2==0?0x8B6B56:0x49372E,r(1,.25f,.2f),r(5,.42f,.25f),r(10,.18f,.15f));}
   case GLASSES -> {s.loft(0,0,0x34465C,r(0,3.1f,2.1f),r(1,5.2f,3),r(8,5.2f,3),r(11,4.3f,2.6f),r(12,3.2f,2));s.box(-4.8f,2,-3.15f,-3.9f,9,-2.8f,0x202B3B);s.box(3.9f,2,-3.15f,4.8f,9,-2.8f,0x202B3B);}
   case FROG -> {s.loft(0,0,0x69B94B,r(0,3.5f,2.8f),r(2,6.2f,4),r(6,7,4.2f),r(9,5.8f,3.7f),r(11,3.5f,2.7f));s.ball(0,5,-3.8f,4.4f,3.5f,.45f,0x8AD76A);s.ball(-5,8,0,1.5f,2.2f,1.4f,0x5DAD42);s.ball(5,8,0,1.5f,2.2f,1.4f,0x5DAD42);}
   case CAT -> {s.loft(0,0,0xB9A18A,r(0,2.3f,2),r(2,3.8f,3),r(7,4,3.1f),r(10,3.1f,2.5f),r(12,2,1.8f));s.ball(0,4,-3.25f,3.4f,3.4f,.45f,0xE7D8C5);s.loft(0,3,0xB9A18A,r(2,.8f,.8f),r(5,1.2f,1.2f),r(9,.7f,.7f),r(12,.15f,.2f));}
   case FOX -> {s.loft(0,0,0xD87532,r(0,2,1.8f),r(2,3.5f,2.5f),r(8,3.2f,2.4f),r(11,2.5f,2));s.ball(0,5,-3,3,3.3f,.45f,0xF3D8B2);s.loft(0,4,0xD87532,r(0,.4f,.4f),r(4,1,1),r(8,.8f,.8f),r(12,.1f,.1f));}
   case PANDA -> {s.loft(0,0,0x25252B,r(0,3.2f,2.5f),r(2,5.4f,4),r(7,6,4.4f),r(10,5,3.8f),r(12,3.3f,2.5f));s.ball(0,5,-4.1f,4.1f,4.2f,.5f,0xF1EEE5);s.ball(-4.7f,9,0,1.5f,2,1.5f,0x25252B);s.ball(4.7f,9,0,1.5f,2,1.5f,0x25252B);}
   case AXOLOTL -> {s.loft(0,0,0xE78FA9,r(0,2.2f,2),r(2,4.2f,2.7f),r(6,4.4f,2.8f),r(10,3.7f,2.5f),r(12,2.4f,1.8f));for(int side:new int[]{-1,1})for(int i=0;i<3;i++)s.loft(side*(4.5f+i*.5f),0,0xE78FA9,r(2+i,.15f,.2f),r(6+i,.75f,.55f),r(9+i,.1f,.1f));s.loft(0,2,0xF8B8C7,r(7,.5f,.6f),r(10,1.8f,1.4f),r(14,.1f,.1f));}
   case DRAGON -> {s.loft(0,0,0x477D5E,r(0,2.4f,2),r(2,4.2f,2.8f),r(8,4.4f,3),r(11,3.5f,2.5f),r(12,2.2f,1.8f));s.ball(0,4,-3.1f,2.8f,3.2f,.4f,0xA6CBA1);for(int side:new int[]{-1,1})s.loft(side*3,0,0xA6CBA1,r(1,.3f,.4f),r(5,3.6f,.3f),r(9,4.8f,.2f));s.loft(0,3,0x3D765A,r(3,1,1),r(8,1.1f,1.1f),r(13,.1f,.1f));}
   case ROBOT -> {s.box(-4.5f,0,-2.8f,4.5f,11,2.8f,0x7C8998);s.box(-3.5f,1,-3.2f,3.5f,9,-2.8f,0xAAB7C5);s.box(-2.2f,3,-3.5f,2.2f,5,-3.2f,0x35D9F5);s.box(-4.9f,10,-2.7f,4.9f,12,2.7f,0x5E6C7D);}
   case PENGUIN -> {s.loft(0,0,0x252D39,r(0,2.5f,2.4f),r(2,4.8f,4),r(7,5.2f,4.3f),r(11,4.1f,3.5f),r(13,2.5f,2.4f));s.ball(0,5,-4,3.5f,4.4f,.5f,0xF5F2E9);}
   case MUSHROOM -> {s.loft(0,0,0xE9D8BE,r(0,2.1f,1.8f),r(2,3,2.3f),r(8,2.8f,2.1f),r(11,2.2f,1.8f),r(12,1.6f,1.4f));s.loft(0,0,0xB44C53,r(8,.3f,.3f),r(10,4,3.5f),r(12,5.8f,4.7f),r(14,4.8f,4));}
   default -> s.loft(0,0,0xB98B70,r(0,2.8f,2.2f),r(2,4.5f,3),r(7,4.8f,3.3f),r(11,3.8f,2.7f),r(12.5f,2.5f,2));
  }
 }
 public static void arm(Shapes s,Config.Look l,int side){
  float x=0; int c=switch(l){case FROG->0x69B94B;case CAT->0xB9A18A;case FOX->0xD87532;case PANDA->0x25252B;case AXOLOTL->0xE78FA9;case DRAGON->0x477D5E;case ROBOT->0x7C8998;case PENGUIN->0x252D39;case MUSHROOM->0xE9D8BE;default->0x8A6B56;};
  if(l==Config.Look.ROBOT){s.box(x-1.7f,0,-1.7f,x+1.7f,7,1.7f,c);s.box(x-2,2,-2,x+2,4,2,0xAAB7C5);s.box(x-1.4f,7,-1.4f,x+1.4f,9,1.4f,0x35D9F5);return;}
  s.loft(x,0,c,r(-1,1,1),r(2,1.8f,1.6f),r(6,1.4f,1.3f),r(8,1,1));
  if(l==Config.Look.FROG||l==Config.Look.CAT||l==Config.Look.FOX||l==Config.Look.PANDA){s.ball(x,8,0,1.7f,1.2f,1.5f,c);for(int i=-1;i<=1;i++)s.ball(x+i,9,-.6f,.4f,.7f,.35f,0xE8D8C5);}
  if(l==Config.Look.AXOLOTL)for(int i=-1;i<=1;i++)s.ball(x+i,2,-.6f,.5f,.7f,.3f,0xF8B8C7);
 }
 public static void leg(Shapes s,Config.Look l){
  int c=switch(l){case FROG->0x5DAD42;case CAT->0xB9A18A;case FOX->0xD87532;case PANDA->0x25252B;case AXOLOTL->0xE78FA9;case DRAGON->0x477D5E;case ROBOT->0x7C8998;case PENGUIN->0x252D39;case MUSHROOM->0xE9D8BE;default->0x8A6B56;};
  if(l==Config.Look.ROBOT){s.box(-1.5f,0,-1.5f,1.5f,7,1.5f,c);s.box(-1.9f,7,-2,1.9f,9,2,0x35D9F5);s.box(-2,9,-2.7f,2,11,2.7f,0x5E6C7D);return;}
  s.loft(0,0,c,r(0,1,1),r(4,1.7f,1.6f),r(8,1.2f,1.1f));
  if(l==Config.Look.PENGUIN)s.ball(0,9,-1,1.8f,.9f,2.4f,0xE9A43C);
  else if(l==Config.Look.MUSHROOM)s.ball(0,9,0,1.1f,.9f,1.2f,0xB44C53);
  else s.ball(0,9,-.8f,1.6f,1,1.8f,l==Config.Look.DRAGON?0xE9B84C:c);
 }
}