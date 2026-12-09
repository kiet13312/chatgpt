package com.kiet13312.chatlgbtgame;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class GameView extends View {
    private static final float W=960,H=540,WORLD_W=2400,WORLD_H=1600;
    private static final int WHITE=Color.WHITE, DARK=Color.rgb(20,37,60), GOLD=Color.rgb(255,193,56), GREEN=Color.rgb(56,169,105), BLUE=Color.rgb(57,133,218), PURPLE=Color.rgb(139,91,205), RED=Color.rgb(220,79,75);
    private final Paint p=new Paint(3); private final RectF rr=new RectF();
    private final SharedPreferences save; private final Random rng=new Random();
    private final Bitmap gardenArt,fishArt,studioArt,townMapArt;
    private String screen="WORLD",notice="Chào mừng đến với Chat LGBT Game!",plantPick="PEA";
    private int coins,gems,energy,xp,level,rod,character,dayFish,miniScore,wood=32,stone=24,glass=8,blocks;
    private boolean giftClaimed,paused,over,hooked,casting,reeling,studioRun,buildMode,heistWon,hasCar,hasHouse,inCar,cityJob,eraseMode;
    private int sun=200,kills,gardenLevel=1,fishKg=35,fishPct,heistGems,raceLane=1,raceTime,tankHp=3,tankPts,variable=1;
    private float t,last,spawn,sunTick,fishWait,fishX=610,fishY=310,guardX=760,heroX=180,heroY=430,studioX=770;
    private float cityClock,cityX=280,cityY=360,carX=280,carY=360,jobX=720,jobY=175;
    private String buildReturn="WORLD";
    private int selectedBlock=1;
    private float touchStartX,touchStartY;
    private int feedIndex;
    private boolean commentsOpen;
    private final boolean[] discovered=new boolean[21];
    private Landmark cutsceneLandmark;
    private final boolean[] feedLiked=new boolean[5];
    private final int[] feedLikes={128,94,231,178,86};
    private final byte[] houseBlocks=new byte[112];
    private final Plant[][] garden=new Plant[5][9];
    private final boolean[] blocksPlaced=new boolean[40];
    private final List<Zombie> zombies=new ArrayList<>();
    private final List<Bullet> bullets=new ArrayList<>();
    private final List<Foe> foes=new ArrayList<>();
    private final List<String> code=new ArrayList<>();
    private float scale=1,ox,oy;
    private float worldX=1100,worldY=760,targetX=1100,targetY=760;
    private boolean moving;
    private int nearby=-1;
    private String arcadeType="";
    private int arcadeScore,arcadeRound,selectedTile=-1,keeperLane=1,petHunger=45,petHappy=55,petClean=60,misses;
    private float noteY=-35,tagEnemyX=700,tagEnemyY=330;
    private final int[] puzzleTiles=new int[16];
    private final float[] farmCrop=new float[6];
    private final boolean[] tagFound=new boolean[5];
    private static final class Landmark {
        final float x,y; final String name,subtitle,mode; final int color;
        Landmark(float x,float y,String name,String subtitle,String mode,int color){this.x=x;this.y=y;this.name=name;this.subtitle=subtitle;this.mode=mode;this.color=color;}
    }
    private final Landmark[] landmarks={
        new Landmark(350,300,"GARDEN DEFENSE","Vườn cây chiến thuật","GARDEN",GREEN),
        new Landmark(900,250,"CÂU CÁ VẠN CÂN","Hồ câu cá & nâng cần","FISH",BLUE),
        new Landmark(1580,250,"SCRATCHBETTER","Xưởng sáng tạo game","STUDIO",PURPLE),
        new Landmark(2010,320,"SÂN THỂ THAO","Sút bóng ghi điểm","SPORT",GREEN),
        new Landmark(650,620,"PUZZLE PARK","Ghép màu & giải đố","PUZZLE",PURPLE),
        new Landmark(1320,500,"NHẠC HỘI","Nhịp điệu & phản xạ","RHYTHM",Color.rgb(219,94,153)),
        new Landmark(250,880,"RUNNER TRAIL","Chạy vượt chướng ngại","RUNNER",GOLD),
        new Landmark(880,1110,"TANK TRACK","Đường đua xe tăng","TANK",BLUE),
        new Landmark(420,1290,"SPEED CIRCUIT","Đua xe 3 làn","RACE",RED),
        new Landmark(360,1480,"PET VILLAGE","Chăm sóc thú cưng","PET",Color.rgb(232,143,177)),
        new Landmark(1300,1370,"FARM & TYCOON","Nông trại và cửa hàng","FARM",GREEN),
        new Landmark(1800,1050,"PIXEL ISLAND","Sinh tồn & xây dựng","SURVIVAL",Color.rgb(145,112,75)),
        new Landmark(2110,1200,"GEM CITY","Mê cung tìm kho báu","HEIST",Color.rgb(170,118,68)),
        new Landmark(1950,680,"ARCADE PLAZA","Mini game tổng hợp","MINI",GOLD),
        new Landmark(2210,450,"STRATEGY CASTLE","Chiến thuật thủ thành","MOBA",PURPLE),
        new Landmark(1120,950,"COLOR TAG ARENA","Sinh tồn né chạm","TAG",RED),
        new Landmark(1660,1450,"BUILD & CREATE","Sandbox tự do","SURVIVAL",GREEN),
        new Landmark(1030,570,"TOWN TYCOON","Xây dựng thị trấn","TYCOON",Color.rgb(205,151,67)),
        new Landmark(1710,820,"SUNPORT CITY","Thành phố mở • xe • việc làm","CITY",BLUE),
        new Landmark(1420,1180,"KHU NHÀ Ở","Mua đất • xây nhà khối","BUILD",GOLD),
        new Landmark(2020,930,"SHOWROOM XE","Mua và lái thử xe","GARAGE",RED)
    };

    private static final class Plant { String type; int hp; float cd; Plant(String t){type=t;hp=t.equals("NUT")?220:70;} }
    private static final class Zombie { int row,hp=100;float x,bite;Zombie(int r){row=r;x=790;} }
    private static final class Bullet {int row;float x;Bullet(int r,float x){row=r;this.x=x;} }
    private static final class Foe {float x,y,s;Foe(float a,float b,float c){x=a;y=b;s=c;} }

    public GameView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);save=c.getSharedPreferences("chat_lgbt_game",Context.MODE_PRIVATE);
        coins=save.getInt("coins",1200);gems=save.getInt("gems",40);energy=save.getInt("energy",100);xp=save.getInt("xp",0);level=save.getInt("level",1);rod=save.getInt("rod",1);character=save.getInt("character",0);gardenLevel=save.getInt("gardenLevel",1);dayFish=save.getInt("dayFish",0);giftClaimed=save.getBoolean("gift",false);variable=save.getInt("variable",1);wood=save.getInt("wood",32);stone=save.getInt("stone",24);glass=save.getInt("glass",8);hasCar=save.getBoolean("hasCar",false);hasHouse=save.getBoolean("hasHouse",false);cityX=save.getFloat("cityX",280);cityY=save.getFloat("cityY",360);carX=save.getFloat("carX",280);carY=save.getFloat("carY",360);feedIndex=Math.max(0,Math.min(4,save.getInt("feedIndex",0)));for(int i=0;i<feedLiked.length;i++){feedLiked[i]=save.getBoolean("feedLiked"+i,false);feedLikes[i]=save.getInt("feedLikes"+i,feedLikes[i]);}
        for(int i=0;i<discovered.length;i++)discovered[i]=save.getBoolean("discovered"+i,false);gardenArt=vector(R.drawable.garden_art);fishArt=vector(R.drawable.fishing_art);studioArt=vector(R.drawable.studio_art);townMapArt=buildTownMapBitmap();
        worldX=save.getFloat("worldX",1100);worldY=save.getFloat("worldY",760);targetX=worldX;targetY=worldY;String savedHouse=save.getString("houseBlocks","");for(int i=0;i<Math.min(houseBlocks.length,savedHouse.length());i++)houseBlocks[i]=(byte)Math.max(0,savedHouse.charAt(i)-48);for(byte v:houseBlocks)if(v>0)blocks++;
        for(int i=0;i<puzzleTiles.length;i++)puzzleTiles[i]=i/4;
        setFocusable(true);}
    private Bitmap vector(int id){try{Drawable d=getResources().getDrawable(id,null);Bitmap b=Bitmap.createBitmap(720,480,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);d.setBounds(0,0,720,480);d.draw(c);return b;}catch(Exception e){return null;}}
    private Bitmap loadAssetBitmap(String name){
        try(InputStream in=getContext().getAssets().open(name)){return BitmapFactory.decodeStream(in);}
        catch(Exception e){return null;}
    }

    private Bitmap buildTownMapBitmap(){
        Bitmap b=Bitmap.createBitmap(1200,800,Bitmap.Config.ARGB_8888);
        Canvas m=new Canvas(b);m.scale(.5f,.5f);drawTownMap(m);return b;
    }
    private int shade(int c,float f){return Color.rgb(Math.max(0,Math.min(255,(int)(Color.red(c)*f))),Math.max(0,Math.min(255,(int)(Color.green(c)*f))),Math.max(0,Math.min(255,(int)(Color.blue(c)*f))));}
    private void detailTree(Canvas c,float x,float y,float r,int n){
        p.setColor(Color.argb(60,20,34,23));c.drawOval(x-r,y+r*.45f,x+r,y+r*.9f,p);
        p.setColor(Color.rgb(105,73,48));c.drawRoundRect(x-r*.13f,y-r*.05f,x+r*.13f,y+r*.9f,5,5,p);
        p.setColor(Color.rgb(45,122,67));c.drawCircle(x,y-r*.35f,r*.76f,p);
        p.setColor(Color.rgb(62,151,76));c.drawCircle(x-r*.33f,y-r*.44f,r*.48f,p);
        p.setColor(Color.rgb(81,170,83));c.drawCircle(x+r*.31f,y-r*.52f,r*.42f,p);
        p.setColor(Color.argb(60,232,255,178));c.drawCircle(x-r*.17f,y-r*.65f,r*.19f,p);
        if(n%4==0){p.setColor(Color.rgb(247,123,133));c.drawCircle(x+r*.3f,y-r*.2f,5,p);c.drawCircle(x-r*.32f,y-r*.12f,5,p);}
    }
    private void flowerBed(Canvas c,float x,float y,float w,float h,int n){
        box(c,x,y,w,h,Color.rgb(83,132,68),8);
        for(int i=0;i<w/25;i++){float fx=x+12+i*24,fy=y+h*.48f+(float)Math.sin(i+n)*h*.14f;p.setColor(Color.rgb(49,111,56));c.drawLine(fx,fy,fx,fy+h*.28f,p);
            int col=n%2==0?Color.rgb(255,186,105):Color.rgb(245,130,169);p.setColor(col);
            for(int q=0;q<5;q++){double a=q*Math.PI*2/5;c.drawCircle(fx+(float)Math.cos(a)*6,fy+(float)Math.sin(a)*6,4,p);}
            p.setColor(Color.rgb(255,238,163));c.drawCircle(fx,fy,3,p);}
    }
    private void mapBench(Canvas c,float x,float y){
        p.setColor(Color.argb(55,20,30,25));c.drawOval(x,y+18,x+88,y+27,p);
        p.setColor(Color.rgb(102,68,43));c.drawRect(x+9,y+5,x+16,y+28,p);c.drawRect(x+72,y+5,x+79,y+28,p);
        p.setColor(Color.rgb(176,117,65));c.drawRect(x,y,x+88,y+9,p);c.drawRect(x+3,y-7,x+85,y-1,p);c.drawRect(x+3,y+9,x+85,y+15,p);
        p.setColor(Color.rgb(94,59,38));c.drawLine(x+5,y+4,x+83,y+4,p);
    }
    private void mapLamp(Canvas c,float x,float y){
        p.setColor(Color.argb(60,20,25,20));c.drawOval(x-8,y+20,x+18,y+28,p);
        p.setColor(Color.rgb(67,70,73));c.drawRoundRect(x,y-5,x+7,y+27,3,3,p);
        p.setColor(Color.rgb(246,218,151));rr.set(x-7,y-30,x+15,y-6);c.drawRoundRect(rr,6,6,p);
        p.setColor(Color.argb(65,255,215,120));c.drawCircle(x+4,y-18,20,p);
        p.setColor(Color.rgb(64,67,70));c.drawRect(x-9,y-35,x+17,y-30,p);
    }
    private void detailBuilding(Canvas c,float x,float y,float w,float h,int wall,int roof,String title,boolean shop){
        p.setColor(Color.argb(65,20,30,25));c.drawOval(x+5,y+h-2,x+w+15,y+h+17,p);
        box(c,x,y+18,w,h-18,wall,8);
        p.setColor(shade(wall,.78f));c.drawRect(x+w-13,y+26,x+w,y+h-7,p);
        Path r=new Path();r.moveTo(x-13,y+28);r.lineTo(x+w*.5f,y-35);r.lineTo(x+w+13,y+28);r.close();p.setColor(roof);c.drawPath(r,p);
        p.setColor(shade(roof,.72f));c.drawRect(x-13,y+25,x+w+13,y+34,p);
        p.setColor(Color.argb(65,255,240,210));p.setStrokeWidth(3);for(int i=0;i<4;i++){float q=x+14+i*(w-20)/4;c.drawLine(q,y+20,q+w*.14f,y+1,p);}
        for(int i=0;i<2;i++){float wx=x+17+i*(w-52)*.5f,wy=y+51;p.setColor(Color.rgb(94,155,187));rr.set(wx,wy,wx+28,wy+29);c.drawRoundRect(rr,4,4,p);
            p.setColor(Color.rgb(239,227,198));p.setStrokeWidth(4);c.drawLine(wx+14,wy,wx+14,wy+29,p);c.drawLine(wx,wy+14,wx+28,wy+14,p);}
        p.setColor(Color.rgb(103,69,47));rr.set(x+w*.42f,y+h-55,x+w*.61f,y+h-6);c.drawRoundRect(rr,5,5,p);
        p.setColor(Color.rgb(246,209,132));c.drawCircle(x+w*.57f,y+h-31,3,p);
        p.setColor(Color.rgb(247,231,188));box(c,x+w*.5f-46,y+9,92,22,Color.rgb(249,231,189),5);
        txt(c,title,x+w*.5f,y+25,11,Color.rgb(76,55,42),true,Paint.Align.CENTER);
        if(shop){for(int i=0;i<6;i++){p.setColor(i%2==0?Color.rgb(240,95,91):Color.WHITE);c.drawRect(x+9+i*(w-18)/6,y+19,x+9+(i+1)*(w-18)/6,y+29,p);}}
        for(int i=0;i<2;i++){p.setColor(Color.rgb(61,114,59));c.drawRect(x+8+i*(w-29),y+h-4,x+14+i*(w-29),y+h+8,p);p.setColor(Color.rgb(247,157,117));c.drawCircle(x+11+i*(w-29),y+h-9,7,p);}
    }
    private void fountainArt(Canvas c,float x,float y){
        p.setColor(Color.argb(55,20,28,26));c.drawOval(x-170,y+60,x+170,y+100,p);
        p.setColor(Color.rgb(183,177,151));c.drawOval(x-163,y-56,x+163,y+75,p);
        p.setColor(Color.rgb(111,139,147));c.drawOval(x-145,y-45,x+145,y+61,p);
        p.setColor(Color.rgb(54,161,199));c.drawOval(x-126,y-34,x+126,y+48,p);
        p.setColor(Color.rgb(126,214,225));c.drawArc(x-110,y-25,x+110,y+41,190,155,false,p);
        p.setColor(Color.rgb(193,188,164));c.drawRoundRect(x-48,y-39,x+48,y+22,12,12,p);
        p.setColor(Color.rgb(111,157,164));c.drawRoundRect(x-31,y-60,x+31,y+18,9,9,p);
        p.setColor(Color.rgb(92,198,222));c.drawOval(x-21,y-74,x+21,y-51,p);
        p.setColor(Color.argb(140,198,241,242));c.drawLine(x,y-51,x-12,y-96,p);c.drawLine(x,y-51,x+14,y-91,p);
        p.setColor(Color.rgb(255,249,210));c.drawCircle(x-12,y-96,4,p);c.drawCircle(x+14,y-91,4,p);
    }
    private void ferrisWheel(Canvas c,float x,float y){
        p.setColor(Color.rgb(67,70,78));p.setStrokeWidth(13);c.drawLine(x-75,y+108,x,y,p);c.drawLine(x+75,y+108,x,y,p);
        p.setColor(Color.rgb(237,209,157));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);c.drawCircle(x,y,104,p);p.setStrokeWidth(4);
        for(int i=0;i<12;i++){double a=i*Math.PI/6;c.drawLine(x,y,x+(float)Math.cos(a)*104,y+(float)Math.sin(a)*104,p);}p.setStyle(Paint.Style.FILL);
        int[] cols={GOLD,BLUE,RED,GREEN,PURPLE};for(int i=0;i<8;i++){double a=i*Math.PI/4;float xx=x+(float)Math.cos(a)*104,yy=y+(float)Math.sin(a)*104;p.setColor(cols[i%cols.length]);rr.set(xx-14,yy-12,xx+14,yy+15);c.drawRoundRect(rr,5,5,p);p.setColor(WHITE);c.drawCircle(xx,yy,3,p);}
        p.setColor(Color.rgb(76,79,83));c.drawCircle(x,y,14,p);p.setColor(GOLD);c.drawCircle(x,y,8,p);
    }
    private void harborArt(Canvas c){
        p.setColor(Color.rgb(47,147,190));c.drawOval(90,1050,760,1540,p);
        p.setColor(Color.rgb(107,206,216));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);c.drawArc(110,1070,740,1520,190,155,false,p);p.setStyle(Paint.Style.FILL);
        for(int i=0;i<9;i++){float x=135+i*64,y=1120+(i%3)*90;p.setColor(Color.argb(60,235,255,255));c.drawLine(x,y,x+36,y-6,p);}
        p.setColor(Color.rgb(96,67,46));c.drawRect(135,1300,570,1360,p);for(int i=0;i<11;i++){p.setColor(i%2==0?Color.rgb(154,108,68):Color.rgb(176,128,78));c.drawRect(140+i*39,1304,176+i*39,1357,p);}
        // little boat and lily pads
        p.setColor(Color.rgb(104,66,44));Path boat=new Path();boat.moveTo(292,1183);boat.lineTo(437,1183);boat.lineTo(404,1226);boat.lineTo(326,1226);boat.close();c.drawPath(boat,p);
        p.setColor(Color.rgb(238,223,183));c.drawRect(350,1162,356,1184,p);Path sail=new Path();sail.moveTo(356,1164);sail.lineTo(414,1182);sail.lineTo(356,1182);sail.close();p.setColor(Color.rgb(243,236,211));c.drawPath(sail,p);
        for(int i=0;i<6;i++){float x=190+i*82,y=1082+(i%2)*305;p.setColor(Color.rgb(72,157,95));c.drawOval(x,y,x+31,y+15,p);p.setColor(Color.rgb(245,187,128));c.drawCircle(x+14,y+6,3,p);}
    }
    private void sportsArt(Canvas c){
        box(c,1650,640,560,340,Color.rgb(50,126,73),24);box(c,1674,660,512,300,Color.rgb(71,151,82),12);
        p.setColor(Color.argb(200,240,248,222));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);c.drawRect(1687,672,2175,947,p);c.drawLine(1931,672,1931,947,p);c.drawCircle(1931,810,59,p);c.drawRect(1687,752,1754,872,p);c.drawRect(2108,752,2175,872,p);p.setStyle(Paint.Style.FILL);
        box(c,1660,770,22,75,WHITE,2);box(c,2174,770,22,75,WHITE,2);
    }
    private void farmArt(Canvas c){
        box(c,1590,1080,760,430,Color.rgb(154,183,104),20);
        for(int row=0;row<7;row++){float yy=1170+row*42;p.setColor(Color.rgb(131,94,51));p.setStrokeWidth(14);c.drawLine(1640,yy,2310,yy,p);for(int col=0;col<15;col++){float xx=1658+col*44;p.setColor(Color.rgb(62,132,57));c.drawLine(xx,yy-6,xx-5,yy-20,p);c.drawLine(xx,yy-6,xx+8,yy-21,p);p.setColor(Color.rgb(105,171,69));c.drawCircle(xx-4,yy-21,5,p);c.drawCircle(xx+7,yy-20,5,p);}}
        detailBuilding(c,1835,1090,245,195,Color.rgb(211,160,111),Color.rgb(159,67,63),"FARM",false);
        p.setColor(Color.rgb(194,154,100));c.drawRect(2110,1140,2200,1295,p);p.setColor(Color.rgb(139,83,54));c.drawRect(2123,1153,2188,1293,p);
    }
    private void racetrackArt(Canvas c){
        p.setColor(Color.rgb(177,179,163));c.drawOval(800,1120,1535,1515,p);p.setColor(Color.rgb(54,60,66));c.drawOval(828,1147,1507,1488,p);
        p.setColor(Color.rgb(102,164,91));c.drawOval(930,1220,1400,1414,p);
        p.setColor(WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);c.drawOval(855,1173,1480,1462,p);p.setStyle(Paint.Style.FILL);
        for(int i=0;i<8;i++){p.setColor(i%2==0?WHITE:Color.rgb(54,59,66));c.drawRect(850+i*86,1139,893+i*86,1157,p);}
        p.setColor(RED);c.drawRect(1150,1110,1160,1050,p);Path flag=new Path();flag.moveTo(1160,1050);flag.lineTo(1210,1064);flag.lineTo(1160,1080);flag.close();p.setColor(WHITE);c.drawPath(flag,p);
    }
    private void drawTownMap(Canvas c){
        c.drawColor(Color.rgb(110,173,99));Random r=new Random(731);
        for(int i=0;i<330;i++){float x=r.nextInt((int)WORLD_W),y=r.nextInt((int)WORLD_H),sz=8+r.nextInt(32);p.setColor(i%3==0?Color.rgb(121,184,106):i%3==1?Color.rgb(101,164,91):Color.rgb(130,189,112));c.drawOval(x-sz,y-sz*.42f,x+sz,y+sz*.42f,p);}
        // waterfall ridge and harbor
        p.setColor(Color.rgb(93,126,94));Path ridge=new Path();ridge.moveTo(0,0);ridge.lineTo(780,0);ridge.lineTo(570,300);ridge.lineTo(290,455);ridge.lineTo(0,390);ridge.close();c.drawPath(ridge,p);
        p.setColor(Color.rgb(66,151,183));c.drawRoundRect(120,55,265,380,65,65,p);p.setColor(Color.rgb(155,221,225));c.drawRoundRect(158,60,211,360,25,25,p);
        harborArt(c);
        // roads through the districts
        road(c,1180,790,450,360);road(c,1180,790,1500,310);road(c,1180,790,2070,400);road(c,1180,790,300,900);
        road(c,1180,790,900,1260);road(c,1180,790,1950,820);road(c,1180,790,1900,1320);road(c,1180,790,570,1440);
        road(c,350,360,790,250);road(c,1500,310,1950,300);road(c,2070,400,2160,860);road(c,900,1260,1350,1370);road(c,1350,1370,1900,1320);
        // central plaza and fountain
        p.setColor(Color.rgb(183,174,145));c.drawOval(830,525,1515,1050,p);p.setColor(Color.rgb(204,194,166));c.drawOval(858,550,1488,1025,p);
        p.setColor(Color.rgb(162,151,126));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);for(int i=0;i<7;i++)c.drawLine(875,575+i*62,1475,575+i*62,p);for(int i=0;i<8;i++)c.drawLine(880+i*82,560,880+i*82,1010,p);p.setStyle(Paint.Style.FILL);
        fountainArt(c,1170,780);
        // shops, civic hall, and colorful destinations
        ferrisWheel(c,1900,220);
        detailBuilding(c,900,125,245,170,Color.rgb(235,213,168),Color.rgb(166,77,74),"TOWN HALL",false);
        detailBuilding(c,420,390,190,145,Color.rgb(233,201,153),Color.rgb(179,79,66),"CAFE",true);
        detailBuilding(c,645,365,180,155,Color.rgb(177,204,198),Color.rgb(67,111,140),"MARKET",true);
        detailBuilding(c,1500,210,235,175,Color.rgb(191,182,220),Color.rgb(92,72,145),"STUDIO",true);
        detailBuilding(c,2050,510,180,145,Color.rgb(231,201,150),Color.rgb(72,135,171),"HOME",false);
        detailBuilding(c,270,745,190,145,Color.rgb(217,190,151),Color.rgb(169,88,64),"HOUSE",false);
        detailBuilding(c,590,1160,180,140,Color.rgb(223,196,157),Color.rgb(76,125,161),"HOUSE",false);
        detailBuilding(c,1450,1020,190,145,Color.rgb(225,198,159),Color.rgb(157,87,67),"HOUSE",false);
        // gardens, park furniture and lampposts
        flowerBed(c,280,555,270,70,1);flowerBed(c,570,555,220,65,2);flowerBed(c,870,465,240,56,3);flowerBed(c,1350,470,240,58,4);
        flowerBed(c,1470,930,220,65,5);flowerBed(c,2200,920,130,60,6);
        mapBench(c,920,990);mapBench(c,1350,990);mapBench(c,690,760);mapBench(c,1590,540);
        mapLamp(c,790,540);mapLamp(c,1530,540);mapLamp(c,820,1030);mapLamp(c,1500,1030);
        sportsArt(c);farmArt(c);racetrackArt(c);
        for(int i=0;i<58;i++){float x=30+(i*137)%2320,y=30+(i*223)%1510;if((x<230||x>2260||y<100||y>1480)||i%3==0)detailTree(c,x,y,24+(i%3)*7,i);}
        for(int i=0;i<18;i++){float x=300+(i*127)%1780,y=270+(i*173)%1100;if(i%2==0)detailTree(c,x,y,18+(i%4)*4,i+5);}
        // paving, road crossings, and small stone trails
        for(int i=0;i<13;i++){float x=950+i*22;p.setColor(i%2==0?WHITE:Color.rgb(225,215,190));c.drawRect(x,1040,x+12,1080,p);}
        for(int i=0;i<16;i++){float x=240+i*114;p.setColor(Color.rgb(127,98,69));c.drawOval(x,1500,x+32,1516,p);}
    }

    private void persist(){save.edit().putInt("coins",coins).putInt("gems",gems).putInt("energy",energy).putInt("xp",xp).putInt("level",level).putInt("rod",rod).putInt("character",character).putInt("gardenLevel",gardenLevel).putInt("dayFish",dayFish).putBoolean("gift",giftClaimed).putInt("variable",variable).putFloat("worldX",worldX).putFloat("worldY",worldY).putInt("wood",wood).putInt("stone",stone).putInt("glass",glass).putBoolean("hasCar",hasCar).putBoolean("hasHouse",hasHouse).putFloat("cityX",cityX).putFloat("cityY",cityY).putFloat("carX",carX).putFloat("carY",carY).putString("houseBlocks",encodeHouse()).apply();}

    @Override protected void onDraw(Canvas c){super.onDraw(c);scale=Math.min(getWidth()/W,getHeight()/H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;c.save();c.translate(ox,oy);c.scale(scale,scale);long now=System.nanoTime();float dt=last==0?.016f:Math.min(.05f,(now-last)/1e9f);last=now;tick(dt);
        switch(screen){case "HUB":case "WORLD":worldScreen(c);break;case "CUTSCENE":cutsceneScreen(c);break;case "GARDEN":gardenScreen(c);break;case "FISH":fishScreen(c);break;case "STUDIO":studioScreen(c);break;case "TANK":tankScreen(c);break;case "HEIST":heistScreen(c);break;case "SURVIVAL":survivalScreen(c);break;case "RACE":raceScreen(c);break;case "MINI":miniScreen(c);break;case "ARCADE":arcadeScreen(c);break;case "CITY":cityScreen(c);break;case "BUILD":buildScreen(c);break;case "ONLINE":onlineScreen(c);break;case "SHOP":shopScreen(c);break;case "BAG":bagScreen(c);break;case "TASK":taskScreen(c);break;default:settingsScreen(c);}c.restore();postInvalidateDelayed(32);}
    private void tick(float d){if(screen.equals("GARDEN")&&!paused&&!over)gardenTick(d);if(screen.equals("FISH")&&!over)fishTick(d);if(screen.equals("STUDIO")&&studioRun){studioX+=d*(35+variable*5);if(studioX>915)studioX=705;}if(screen.equals("TANK")&&!over)tankTick(d);if(screen.equals("HEIST")&&!over){guardX-=d*14;if(guardX<220)guardX=760;if(Math.abs(guardX-heroX)<25&&Math.abs(heroY-430)<42)over=true;}if(screen.equals("RACE")&&!over)raceTick(d);if(screen.equals("WORLD"))worldTick(d);if(screen.equals("CUTSCENE"))t+=d;if(screen.equals("ARCADE"))arcadeTick(d);if(screen.equals("CITY"))cityTick(d);}
    private void bg(Canvas c,int a,int b){p.setShader(new LinearGradient(0,0,0,H,a,b,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);}
    private void txt(Canvas c,String s,float x,float y,float z,int color,boolean bold,Paint.Align align){p.setColor(color);p.setTextSize(z);p.setTextAlign(align);p.setTypeface(Typeface.create("sans-serif-rounded",bold?Typeface.BOLD:Typeface.NORMAL));p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);}
    private void box(Canvas c,float x,float y,float w,float h,int color,float rad){rr.set(x,y,x+w,y+h);p.setColor(color);p.setStyle(Paint.Style.FILL);p.clearShadowLayer();c.drawRoundRect(rr,rad,rad,p);p.setColor(Color.argb(45,255,255,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);c.drawRoundRect(rr,rad,rad,p);p.setStyle(Paint.Style.FILL);}
    private void btn(Canvas c,String s,float x,float y,float w,float h,int color){box(c,x+2,y+4,w,h,Color.argb(65,0,0,0),12);box(c,x,y,w,h,color,12);txt(c,s,x+w/2,y+h/2+6,16,WHITE,true,Paint.Align.CENTER);}
    private void art(Canvas c,Bitmap b,float x,float y,float w,float h){if(b==null)return;c.save();rr.set(x,y,x+w,y+h);Path path=new Path();path.addRoundRect(rr,14,14,Path.Direction.CW);c.clipPath(path);float sc=Math.max(w/b.getWidth(),h/b.getHeight());float sw=w/sc,sh=h/sc;Rect src=new Rect((int)((b.getWidth()-sw)/2),(int)((b.getHeight()-sh)/2),(int)((b.getWidth()+sw)/2),(int)((b.getHeight()+sh)/2));c.drawBitmap(b,src,new RectF(x,y,x+w,y+h),p);c.restore();}
    private void header(Canvas c,String title){box(c,0,0,W,68,Color.argb(235,17,34,59),0);btn(c,"‹",14,12,50,43,Color.rgb(75,94,117));txt(c,title,82,42,23,WHITE,true,Paint.Align.LEFT);txt(c,"Lv."+level+"    🪙 "+coins,810,40,16,GOLD,true,Paint.Align.CENTER);}
    private void top(Canvas c){box(c,15,12,270,55,Color.argb(225,20,42,67),15);txt(c,"K  KIỆT  •  Lv."+level,30,35,17,WHITE,true,Paint.Align.LEFT);txt(c,xp+" / "+(level*100)+" XP",72,55,11,WHITE,false,Paint.Align.LEFT);box(c,700,17,110,36,DARK,14);txt(c,"🪙 "+coins,755,41,15,GOLD,true,Paint.Align.CENTER);box(c,820,17,115,36,DARK,14);txt(c,"💎 "+gems,878,41,15,Color.rgb(120,220,255),true,Paint.Align.CENTER);}
    private void earn(int amount,int exp){coins+=amount;xp+=exp;if(xp>=level*100){xp-=level*100;level++;gems+=2;notice="Lên cấp "+level+"! +2 kim cương";}persist();}

    private void hub(Canvas c){bg(c,Color.rgb(82,166,225),Color.rgb(99,178,115));p.setColor(Color.rgb(68,155,105));c.drawOval(-80,330,530,640,p);c.drawOval(430,350,1050,650,p);top(c);
        btn(c,"SHOP",15,90,90,46,PURPLE);btn(c,"KHO ĐỒ",15,145,90,46,BLUE);btn(c,"NHIỆM VỤ",15,200,90,46,GREEN);btn(c,"CÀI ĐẶT",15,255,90,46,Color.rgb(85,105,127));
        box(c,125,82,820,55,Color.argb(220,20,42,66),15);txt(c,"CHAT LGBT GAME",148,108,24,WHITE,true,Paint.Align.LEFT);txt(c,"Một thế giới • Nhiều trò chơi • Tiến trình dùng chung",148,128,13,Color.rgb(218,235,255),false,Paint.Align.LEFT);txt(c,"⚡ "+energy+"/100",855,116,16,WHITE,true,Paint.Align.CENTER);
        mode(c,125,151,257,160,gardenArt,"GARDEN DEFENSE","Trồng cây • Chặn quái",GREEN);mode(c,394,151,257,160,fishArt,"CÂU CÁ VẠN CÂN","Thả câu • Kéo cá • Nâng cần",BLUE);mode(c,663,151,282,160,studioArt,"SCRATCHBETTER STUDIO","Lắp khối lệnh • Tạo trò chơi",PURPLE);
        tile(c,125,324,196,116,"TANK ADVENTURES","Lái xe tăng • Bắn mục tiêu","TANK",BLUE);tile(c,329,324,196,116,"FURNI HEIST","Thu thập đá quý • Thoát","◆",Color.rgb(170,118,68));tile(c,533,324,196,116,"SINH TỒN KHỐI","Đào • Chế tạo • Xây dựng","▦",GREEN);tile(c,737,324,208,116,"ĐUA XE & MINI","Đua xe • Phản xạ","★",RED);
        box(c,125,454,820,65,Color.argb(220,20,42,66),15);txt(c,"Đăng nhập mỗi ngày",148,481,16,WHITE,true,Paint.Align.LEFT);txt(c,notice,148,503,12,Color.rgb(213,228,245),false,Paint.Align.LEFT);btn(c,giftClaimed?"ĐÃ NHẬN":"🎁 NHẬN QUÀ",756,465,170,43,GOLD);}
    private void mode(Canvas c,float x,float y,float w,float h,Bitmap b,String title,String sub,int col){box(c,x,y,w,h,WHITE,17);art(c,b,x+4,y+4,w-8,h-8);p.setColor(Color.argb(180,8,24,42));c.drawRoundRect(x+4,y+h-57,x+w-4,y+h-4,12,12,p);txt(c,title,x+15,y+h-31,17,WHITE,true,Paint.Align.LEFT);txt(c,sub,x+15,y+h-12,11,WHITE,false,Paint.Align.LEFT);box(c,x+w-42,y+12,30,30,col,15);txt(c,"▶",x+w-27,y+33,14,WHITE,true,Paint.Align.CENTER);}
    private void tile(Canvas c,float x,float y,float w,float h,String title,String sub,String icon,int col){box(c,x,y,w,h,Color.argb(235,255,255,255),16);box(c,x+7,y+8,50,h-16,col,12);txt(c,icon,x+32,y+65,25,WHITE,true,Paint.Align.CENTER);txt(c,title,x+67,y+39,14,DARK,true,Paint.Align.LEFT);txt(c,sub,x+67,y+63,10,Color.rgb(80,99,115),false,Paint.Align.LEFT);}

    private String encodeHouse(){StringBuilder b=new StringBuilder();for(byte v:houseBlocks)b.append((char)(48+Math.max(0,Math.min(6,v))));return b.toString();}
    private float cameraX(){return Math.max(W-WORLD_W,Math.min(0,W/2-worldX));}
    private float cameraY(){return Math.max(H-WORLD_H,Math.min(0,H/2-worldY));}
    private void queueWorldStep(float dx,float dy){targetX=Math.max(45,Math.min(WORLD_W-45,worldX+dx));targetY=Math.max(70,Math.min(WORLD_H-45,worldY+dy));moving=true;}
    private void worldTick(float d){
        t+=d;
        if(moving){float dx=targetX-worldX,dy=targetY-worldY,dist=(float)Math.hypot(dx,dy);if(dist<7)moving=false;else{float step=Math.min(dist,255*d);worldX+=dx/dist*step;worldY+=dy/dist*step;}}
        worldX=Math.max(55,Math.min(WORLD_W-55,worldX));worldY=Math.max(85,Math.min(WORLD_H-55,worldY));
        nearby=-1;float best=135;for(int i=0;i<landmarks.length;i++){float d0=(float)Math.hypot(worldX-landmarks[i].x,worldY-landmarks[i].y);if(d0<best){best=d0;nearby=i;}}
    }
    private void tree(Canvas c,float x,float y,float r){
        p.setColor(Color.argb(65,30,65,40));c.drawCircle(x+5,y+7,r+2,p);p.setColor(Color.rgb(112,83,54));c.drawRect(x-4,y,x+4,y+r+15,p);
        p.setColor(Color.rgb(47,132,69));c.drawCircle(x,y,r,p);p.setColor(Color.rgb(74,164,79));c.drawCircle(x-r*.32f,y-r*.28f,r*.58f,p);p.setColor(Color.rgb(92,183,82));c.drawCircle(x+r*.30f,y-r*.23f,r*.48f,p);
    }
    private void road(Canvas c,float x1,float y1,float x2,float y2){
        p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(76);p.setColor(Color.rgb(192,174,132));c.drawLine(x1,y1,x2,y2,p);
        p.setStrokeWidth(5);p.setColor(Color.rgb(231,218,180));c.drawLine(x1,y1,x2,y2,p);p.setStyle(Paint.Style.FILL);
    }
    private void landmarkArt(Canvas c,Landmark l,int index){
        float x=l.x,y=l.y+(float)Math.sin(t*2+index)*2.2f;
        p.setColor(Color.argb(55,15,26,25));c.drawOval(x-28,y+20,x+29,y+28,p);
        p.setColor(Color.argb(70,255,255,255));c.drawCircle(x,y-14,34,p);
        p.setColor(l.color);c.drawCircle(x,y-14,24,p);
        p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(x,y-14,18,p);p.setStyle(Paint.Style.FILL);
        txt(c,locationGlyph(l.mode),x,y-7,18,WHITE,true,Paint.Align.CENTER);
        box(c,x-95,y+19,190,30,Color.argb(230,13,28,46),8);
        txt(c,l.name,x,y+40,13,WHITE,true,Paint.Align.CENTER);
        if(discovered[index]){p.setColor(Color.rgb(120,222,157));c.drawCircle(x+82,y+20,8,p);txt(c,"✓",x+82,y+24,10,DARK,true,Paint.Align.CENTER);}
    }
    private String locationGlyph(String mode){
        switch(mode){case "FISH":return "⚓";case "GARDEN":return "✿";case "FARM":return "♣";case "CITY":return "⌂";case "STUDIO":return "✎";case "RACE":return "➤";case "SPORT":return "⚽";case "PET":return "♥";case "RHYTHM":return "♫";case "BUILD":case "SURVIVAL":return "▦";case "ARCADE":return "★";default:return "◆";}
    }
    private void drawChibiHuman(Canvas c,float x,float y,int shirt,int hair,boolean main){
        float bob=(float)Math.sin(t*3.1+(main?0:shirt%7))*(moving&&main?3.2f:1.2f);y+=bob;
        p.setColor(Color.argb(75,20,30,27));c.drawOval(x-28,y+22,x+29,y+34,p);
        p.setColor(Color.rgb(32,39,53));rr.set(x-18,y-22,x-3,y+24);c.drawRoundRect(rr,5,5,p);rr.set(x+3,y-22,x+18,y+24);c.drawRoundRect(rr,5,5,p);
        p.setColor(Color.rgb(48,60,78));c.drawLine(x-13,y-12,x-13,y+15,p);c.drawLine(x+9,y-12,x+9,y+15,p);
        p.setColor(Color.rgb(242,242,235));rr.set(x-21,y+17,x-1,y+31);c.drawRoundRect(rr,5,5,p);rr.set(x+1,y+17,x+21,y+31);c.drawRoundRect(rr,5,5,p);
        p.setColor(Color.rgb(60,72,91));c.drawLine(x-18,y+23,x-5,y+23,p);c.drawLine(x+4,y+23,x+17,y+23,p);
        if(!main||shirt!=Color.rgb(65,122,213)){p.setColor(Color.rgb(111,75,53));rr.set(x+14,y-61,x+29,y-18);c.drawRoundRect(rr,5,5,p);p.setColor(Color.rgb(210,166,107));c.drawRect(x+17,y-53,x+26,y-35,p);}
        p.setColor(Color.rgb(244,190,147));rr.set(x-29,y-58,x-18,y-25);c.drawRoundRect(rr,5,5,p);rr.set(x+18,y-58,x+29,y-25);c.drawRoundRect(rr,5,5,p);
        p.setColor(shade(shirt,.72f));rr.set(x-25,y-64,x+25,y-16);c.drawRoundRect(rr,9,9,p);
        p.setColor(shirt);rr.set(x-22,y-62,x+22,y-20);c.drawRoundRect(rr,8,8,p);
        p.setColor(shade(shirt,1.22f));c.drawLine(x-17,y-55,x-17,y-28,p);c.drawLine(x+17,y-55,x+17,y-28,p);
        p.setColor(Color.rgb(248,223,164));c.drawLine(x,y-57,x,y-23,p);rr.set(x-15,y-43,x-4,y-31);c.drawRoundRect(rr,3,3,p);
        Path collar=new Path();collar.moveTo(x-11,y-63);collar.lineTo(x,y-51);collar.lineTo(x+11,y-63);collar.lineTo(x+5,y-43);collar.lineTo(x-5,y-43);collar.close();p.setColor(Color.rgb(255,229,179));c.drawPath(collar,p);
        p.setColor(Color.rgb(237,179,139));rr.set(x-8,y-77,x+8,y-59);c.drawRoundRect(rr,4,4,p);
        p.setColor(Color.rgb(248,202,165));rr.set(x-24,y-119,x+24,y-68);c.drawRoundRect(rr,17,17,p);
        p.setColor(Color.rgb(224,157,124));c.drawCircle(x-23,y-91,7,p);c.drawCircle(x+23,y-91,7,p);
        p.setColor(hair);Path hp=new Path();hp.moveTo(x-25,y-93);hp.quadTo(x-34,y-129,x-10,y-126);hp.quadTo(x+12,y-136,x+26,y-109);hp.lineTo(x+25,y-85);hp.lineTo(x+14,y-97);hp.lineTo(x+6,y-84);hp.lineTo(x-2,y-99);hp.lineTo(x-13,y-87);hp.lineTo(x-22,y-99);hp.close();c.drawPath(hp,p);
        p.setColor(shade(hair,1.28f));c.drawLine(x-16,y-113,x-4,y-124,p);c.drawLine(x+1,y-119,x+13,y-118,p);
        p.setColor(Color.rgb(37,40,52));c.drawCircle(x-9,y-90,3.6f,p);c.drawCircle(x+9,y-90,3.6f,p);
        p.setColor(Color.WHITE);c.drawCircle(x-10,y-91,1.5f,p);c.drawCircle(x+8,y-91,1.5f,p);
        p.setColor(Color.rgb(75,48,45));c.drawLine(x-13,y-98,x-5,y-99,p);c.drawLine(x+6,y-99,x+14,y-98,p);
        p.setColor(Color.rgb(163,78,83));c.drawLine(x-3,y-78,x+4,y-78,p);
        if(main){p.setColor(GOLD);c.drawCircle(x+21,y-118,6,p);p.setColor(Color.WHITE);c.drawCircle(x+21,y-118,2,p);}
    }
    private void drawPlayer(Canvas c,float x,float y){drawChibiHuman(c,x,y,Color.rgb(65,122,213),Color.rgb(46,43,62),true);}
    private void drawTownNpc(Canvas c,float x,float y,int index){
        int[] shirts={Color.rgb(229,113,105),Color.rgb(83,157,123),Color.rgb(238,185,82),Color.rgb(138,114,193),Color.rgb(67,156,185),Color.rgb(72,95,174)};
        int[] hairs={Color.rgb(66,47,43),Color.rgb(145,89,52),Color.rgb(45,43,55),Color.rgb(190,135,82),Color.rgb(92,67,110)};
        drawChibiHuman(c,x,y,shirts[index%shirts.length],hairs[index%hairs.length],false);
        if(index%4==0){box(c,x+19,y-158,39,24,Color.argb(220,255,255,245),7);txt(c,"•••",x+38,y-141,13,DARK,true,Paint.Align.CENTER);}
    }
    private void worldScreen(Canvas c){
        c.drawColor(Color.rgb(102,166,93));float camX=cameraX(),camY=cameraY();c.save();c.translate(camX,camY);
        if(townMapArt!=null){p.setColor(Color.WHITE);p.setFilterBitmap(false);c.drawBitmap(townMapArt,null,new RectF(0,0,WORLD_W,WORLD_H),p);}
        else{p.setColor(Color.rgb(116,183,102));c.drawRect(0,0,WORLD_W,WORLD_H,p);for(int i=0;i<60;i++)detailTree(c,40+(i*97)%2320,40+(i*131)%1510,28,i);}
        for(int i=0;i<landmarks.length;i++)landmarkArt(c,landmarks[i],i);
        float[][] npc={{270,520},{540,720},{760,410},{1020,430},{1420,520},{1810,470},{2070,770},{740,1040},{1100,1170},{1600,890},{2050,1120},{510,1380},{1280,1430},{1770,1320},{940,240},{1520,240}};
        for(int i=0;i<npc.length;i++){float nx=npc[i][0]+(float)Math.sin(t*1.1f+i)*6,ny=npc[i][1]+(float)Math.cos(t*.9f+i)*3;if(Math.hypot(nx-worldX,ny-worldY)>125)drawTownNpc(c,nx,ny,i);}
        drawPlayer(c,worldX,worldY);
        if(moving){p.setColor(Color.argb(145,255,255,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);c.drawCircle(targetX,targetY,22,p);p.setStyle(Paint.Style.FILL);}c.restore();
        box(c,0,0,W,68,Color.argb(225,13,27,46),0);box(c,14,9,238,49,Color.rgb(31,51,73),13);
        p.setColor(Color.rgb(65,122,213));c.drawCircle(42,33,18,p);p.setColor(Color.WHITE);c.drawCircle(42,27,6,p);p.setColor(Color.rgb(31,42,58));c.drawRoundRect(31,33,53,47,6,6,p);txt(c,"KIỆT  •  Lv."+level,75,30,16,WHITE,true,Paint.Align.LEFT);txt(c,xp+"/"+(level*100)+" XP",75,51,11,Color.rgb(205,225,244),false,Paint.Align.LEFT);
        box(c,282,13,106,42,Color.rgb(32,52,75),12);txt(c,"🪙 "+coins,335,40,16,GOLD,true,Paint.Align.CENTER);
        box(c,397,13,94,42,Color.rgb(32,52,75),12);txt(c,"💎 "+gems,444,40,16,Color.rgb(120,220,255),true,Paint.Align.CENTER);
        box(c,500,13,94,42,Color.rgb(32,52,75),12);txt(c,"⚡ "+energy,547,40,16,WHITE,true,Paint.Align.CENTER);
        btn(c,"ONLINE",610,12,78,43,RED);btn(c,"SHOP",696,12,70,43,PURPLE);btn(c,"KHO",774,12,62,43,BLUE);btn(c,"☰",844,12,48,43,GREEN);btn(c,"⚙",900,12,46,43,Color.rgb(85,105,127));
        box(c,16,382,166,139,Color.argb(125,11,26,43),18);btn(c,"▲",71,388,54,35,Color.argb(220,48,76,103));btn(c,"◀",20,428,47,39,Color.argb(220,48,76,103));btn(c,"▼",71,472,54,35,Color.argb(220,48,76,103));btn(c,"▶",129,428,47,39,Color.argb(220,48,76,103));
        box(c,195,478,345,42,Color.argb(195,13,30,49),11);txt(c,"CHẠM ĐẤT ĐỂ ĐI • KHÁM PHÁ TỪNG KHU",210,505,12,WHITE,true,Paint.Align.LEFT);
        if(nearby>=0){Landmark l=landmarks[nearby];box(c,568,468,377,58,Color.argb(238,13,29,49),14);txt(c,l.name+"  •  "+l.subtitle,584,490,12,WHITE,true,Paint.Align.LEFT);txt(c,discovered[nearby]?"ĐÃ KHÁM PHÁ":"ĐIỂM MỚI",585,510,10,Color.rgb(178,220,194),true,Paint.Align.LEFT);btn(c,"VÀO KHU",825,477,108,40,l.color);}
        else{box(c,700,476,245,48,Color.argb(180,13,30,49),12);txt(c,"Đến gần địa điểm để tương tác",822,505,12,WHITE,true,Paint.Align.CENTER);}
    }
    private void enterLandmark(Landmark l){
        moving=false;cutsceneLandmark=l;int index=-1;for(int i=0;i<landmarks.length;i++)if(landmarks[i]==l){index=i;break;}
        if(index>=0){discovered[index]=true;save.edit().putBoolean("discovered"+index,true).apply();}
        screen="CUTSCENE";t=0;
    }
    private String cutsceneStory(Landmark l){
        switch(l.mode){
            case "GARDEN":return "Khu vườn đang vào mùa rực rỡ. Hãy chăm cây và sắp xếp khu vườn của riêng mình.";
            case "FISH":return "Mặt hồ lấp lánh dưới nắng. Chọn cần câu, thả mồi và khám phá những loài cá mới.";
            case "STUDIO":return "Cánh cửa xưởng sáng tạo mở ra. Những khối lệnh nhỏ có thể trở thành trò chơi của bạn.";
            case "CITY":return "Sunport City chào đón bạn với phố mua sắm, công viên, nhà riêng và những chuyến giao hàng.";
            case "BUILD":return "Một lô đất mới đang chờ chủ nhân. Thu thập vật liệu và xây căn nhà theo ý tưởng của bạn.";
            case "FARM":return "Cánh đồng đã sẵn sàng. Gieo hạt, chăm cây và mở rộng nông trại.";
            case "PET":return "Những người bạn nhỏ đang đợi được chăm sóc trong ngôi làng đầy hoa.";
            case "RACE":return "Đường đua đã lên đèn. Hãy chọn làn đường và thử phản xạ của bạn.";
            case "SPORT":return "Sân thể thao đang mở cửa. Luyện tập và ghi những điểm số đầu tiên.";
            case "PUZZLE":return "Những viên gạch màu đang xáo trộn. Tìm các cặp giống nhau để hoàn thành thử thách.";
            case "RHYTHM":return "Âm nhạc vang lên từ quảng trường. Bắt đúng nhịp để tạo nên màn trình diễn.";
            case "SURVIVAL":return "Pixel Island có nhiều tài nguyên và không gian sáng tạo để xây dựng.";
            default:return "Một góc mới của thị trấn đang chờ bạn khám phá. Hãy dạo quanh và thử hoạt động ở đây.";
        }
    }
    private Rect mapSceneRect(String mode){
        switch(mode){
            case "FISH":return new Rect(35,490,520,780);
            case "GARDEN":return new Rect(35,70,525,355);
            case "STUDIO":return new Rect(590,55,1165,390);
            case "CITY":return new Rect(625,45,1170,390);
            case "FARM":return new Rect(770,500,1185,795);
            case "RACE":case "RUNNER":return new Rect(390,505,915,800);
            case "SPORT":case "TAG":case "TANK":return new Rect(700,300,1180,585);
            case "BUILD":case "SURVIVAL":return new Rect(340,500,825,795);
            case "ARCADE":case "RHYTHM":case "PUZZLE":case "MINI":return new Rect(565,45,1170,390);
            case "PET":return new Rect(780,325,1185,620);
            case "HEIST":return new Rect(700,280,1180,570);
            case "TYCOON":return new Rect(190,210,780,545);
            default:return new Rect(360,245,920,560);
        }
    }
    private void drawSceneBackground(Canvas c,String mode){
        if(townMapArt!=null){p.setColor(Color.WHITE);p.setFilterBitmap(true);c.drawBitmap(townMapArt,mapSceneRect(mode),new RectF(0,0,W,H),p);p.setFilterBitmap(false);}
        else bg(c,Color.rgb(86,151,179),Color.rgb(50,83,99));
    }
    private void cutsceneScreen(Canvas c){
        if(cutsceneLandmark==null){screen="WORLD";return;}
        drawSceneBackground(c,cutsceneLandmark.mode);
        p.setColor(Color.argb(80,7,15,29));c.drawRect(0,0,W,H,p);box(c,0,0,W,64,Color.argb(215,9,20,36),0);
        txt(c,"CHAPTER  "+String.format(java.util.Locale.US,"%02d",1+indexOfLandmark(cutsceneLandmark)),28,27,11,GOLD,true,Paint.Align.LEFT);
        txt(c,"KHÁM PHÁ ĐỊA ĐIỂM",28,49,12,Color.rgb(210,226,245),true,Paint.Align.LEFT);
        txt(c,cutsceneLandmark.name,480,46,22,WHITE,true,Paint.Align.CENTER);
        drawTownNpc(c,780,352,3);drawPlayer(c,860,380);
        box(c,28,350,904,164,Color.argb(232,12,27,46),17);
        txt(c,cutsceneLandmark.subtitle,58,386,19,GOLD,true,Paint.Align.LEFT);
        txt(c,cutsceneStory(cutsceneLandmark),58,420,15,WHITE,false,Paint.Align.LEFT);
        txt(c,"Bạn đã mở khóa khu vực này. Cảnh giới thiệu phát trước khi vào.",58,453,12,Color.rgb(196,216,235),false,Paint.Align.LEFT);
        for(int i=0;i<4;i++){p.setColor(i==0?GOLD:Color.argb(110,255,255,255));c.drawCircle(60+i*18,485,4,p);}
        btn(c,"VÀO KHÁM PHÁ",726,462,184,42,GREEN);p.setColor(Color.argb(210,8,17,29));c.drawRect(0,526,W,H,p);
    }
    private int indexOfLandmark(Landmark l){for(int i=0;i<landmarks.length;i++)if(landmarks[i]==l)return i;return 0;}
    private void launchLandmark(Landmark l){
        if(l==null){screen="WORLD";return;}
        switch(l.mode){
            case "GARDEN":screen="WORLD";getContext().startActivity(new Intent(getContext(),GardenDefenseActivity.class));break;case "FISH":screen="WORLD";getContext().startActivity(new Intent(getContext(),FishingGameActivity.class));break;case "STUDIO":screen="WORLD";getContext().startActivity(new Intent(getContext(),ScratchBetterActivity.class));break;case "TANK":screen="WORLD";getContext().startActivity(new Intent(getContext(),TankAdventuresActivity.class));break;case "HEIST":screen="WORLD";getContext().startActivity(new Intent(getContext(),FurniHeist3DActivity.class));break;case "SURVIVAL":startSurvival();break;case "RACE":startRace();break;case "MINI":screen="MINI";miniScore=0;break;
            case "SPORT":startArcade("SPORT");break;case "PUZZLE":startArcade("PUZZLE");break;case "RHYTHM":startArcade("RHYTHM");break;case "RUNNER":startArcade("RUNNER");break;
            case "PET":startArcade("PET");break;case "FARM":startArcade("FARM");break;case "MOBA":startArcade("STRATEGY");break;case "TAG":startArcade("TAG");break;case "TYCOON":startArcade("TYCOON");break;case "CITY":startCity();break;case "BUILD":startBuild("WORLD");break;case "GARAGE":startCity();break;
        }
    }
    private void startArcade(String type){
        screen="ARCADE";arcadeType=type;foes.clear();spawn=.8f;arcadeScore=0;arcadeRound=0;misses=0;over=false;t=0;noteY=-35;selectedTile=-1;raceLane=1;heroX=480;heroY=370;tagEnemyX=760;tagEnemyY=150;Arrays.fill(farmCrop,0);Arrays.fill(tagFound,false);
        if(type.equals("PUZZLE")){for(int i=0;i<16;i++)puzzleTiles[i]=i/4;for(int i=15;i>0;i--){int j=rng.nextInt(i+1),v=puzzleTiles[i];puzzleTiles[i]=puzzleTiles[j];puzzleTiles[j]=v;}}
        if(type.equals("SPORT"))keeperLane=rng.nextInt(3);
    }
    private void arcadeTick(float d){
        t+=d;
        if(arcadeType.equals("RUNNER")){spawn-=d;if(spawn<=0){foes.add(new Foe(330+rng.nextInt(3)*150,-30,170));spawn=.85f;}Iterator<Foe> it=foes.iterator();while(it.hasNext()){Foe f=it.next();f.y+=f.s*d;if(f.y>500){it.remove();arcadeScore++;}else if(Math.abs(f.x-(330+raceLane*150))<35&&f.y>390&&f.y<465)over=true;}}
        else if(arcadeType.equals("RHYTHM")){noteY+=210*d;if(noteY>465){misses++;noteY=-30;arcadeRound++;if(misses>=4)over=true;}}
        else if(arcadeType.equals("TAG")){float dx=heroX-tagEnemyX,dy=heroY-tagEnemyY,dist=(float)Math.hypot(dx,dy);if(dist>1){tagEnemyX+=dx/dist*70*d;tagEnemyY+=dy/dist*70*d;}if(dist<30)over=true;}
        else if(arcadeType.equals("FARM")){for(int i=0;i<farmCrop.length;i++)if(farmCrop[i]>0&&farmCrop[i]<8)farmCrop[i]+=d;}
        else if(arcadeType.equals("PET")){if(t>7){petHunger=Math.min(100,petHunger+3);petClean=Math.max(0,petClean-1);t=0;}}
        else if(arcadeType.equals("STRATEGY")){if(arcadeRound>0&&t>.9f){arcadeScore=Math.min(100,arcadeScore+1);t=0;if(arcadeScore>=100)over=true;}}
        else if(arcadeType.equals("TYCOON")){if(t>5){coins+=2;t=0;persist();}}
    }
    private void arcadeScreen(Canvas c){
        drawSceneBackground(c,"ARCADE");p.setColor(Color.argb(50,9,20,34));c.drawRect(0,0,W,H,p);header(c,arcadeTitle());if(over){result(c,"HOÀN THÀNH!","Điểm: "+arcadeScore+"  •  Thử lại hoặc quay về bản đồ",arcadeScore>0);return;}
        switch(arcadeType){
            case "PUZZLE":
                txt(c,"GHÉP CẶP CÙNG MÀU • CHỌN 2 Ô GIỐNG NHAU",480,108,17,WHITE,true,Paint.Align.CENTER);
                for(int i=0;i<16;i++){float x=285+(i%4)*100,y=140+(i/4)*82;int v=puzzleTiles[i];int[] colors={BLUE,GOLD,GREEN,PURPLE};box(c,x,y,88,70,v<0?Color.rgb(49,66,80):colors[v],13);if(v>=0)txt(c,"◆",x+44,y+48,30,WHITE,true,Paint.Align.CENTER);if(selectedTile==i){p.setColor(WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);rr.set(x,y,x+88,y+70);c.drawRoundRect(rr,13,13,p);p.setStyle(Paint.Style.FILL);}}
                txt(c,"Cặp đã ghép: "+arcadeScore/20+" / 8",480,500,16,GOLD,true,Paint.Align.CENTER);break;
            case "RUNNER":
                txt(c,"NEO LÀN • TRÁNH CHƯỚNG NGẠI",480,110,18,WHITE,true,Paint.Align.CENTER);box(c,250,130,460,340,Color.rgb(48,58,69),18);for(int i=1;i<3;i++)c.drawLine(250+i*153,130,250+i*153,470,p);p.setColor(BLUE);rr.set(330+raceLane*150-22,405,330+raceLane*150+22,455);c.drawRoundRect(rr,12,12,p);for(Foe f:foes){p.setColor(RED);c.drawCircle(f.x,f.y,18,p);}btn(c,"◀",300,475,100,45,BLUE);btn(c,"▶",560,475,100,45,BLUE);txt(c,"Điểm "+arcadeScore,480,155,14,GOLD,true,Paint.Align.CENTER);break;
            case "RHYTHM":
                txt(c,"NHẤN NHỊP KHI NỐT NHẠC ĐẾN VẠCH",480,110,18,WHITE,true,Paint.Align.CENTER);box(c,190,155,580,300,Color.rgb(44,65,89),20);p.setColor(Color.rgb(245,221,135));p.setStrokeWidth(5);c.drawLine(230,365,730,365,p);p.setColor(PURPLE);c.drawCircle(480,noteY,26,p);btn(c,"NHẤN NHỊP!",360,430,240,58,GREEN);txt(c,"Chuỗi đúng: "+arcadeScore+"  •  Lỡ nhịp: "+misses+"/4",480,510,15,WHITE,true,Paint.Align.CENTER);break;
            case "PET":
                txt(c,"PET VILLAGE • CHĂM BẠN THÚ CƯNG",480,120,20,WHITE,true,Paint.Align.CENTER);box(c,330,155,300,245,Color.rgb(243,222,179),25);p.setColor(Color.rgb(238,180,137));c.drawCircle(480,270,82,p);p.setColor(Color.rgb(102,74,63));c.drawCircle(448,255,10,p);c.drawCircle(512,255,10,p);p.setColor(WHITE);c.drawOval(464,283,496,303,p);txt(c,"Đói "+petHunger+"%   Vui "+petHappy+"%   Sạch "+petClean+"%",480,435,16,WHITE,true,Paint.Align.CENTER);btn(c,"CHO ĂN",210,465,150,48,GOLD);btn(c,"CHƠI",405,465,150,48,GREEN);btn(c,"TẮM",600,465,150,48,BLUE);break;
            case "SPORT":
                txt(c,"SÚT BÓNG • CHỌN 1 TRONG 3 GÓC KHUNG THÀNH",480,110,17,WHITE,true,Paint.Align.CENTER);box(c,255,165,450,265,Color.rgb(52,133,81),18);box(c,365,200,230,160,WHITE,8);box(c,375,210,210,140,Color.rgb(78,150,211),4);for(int i=0;i<3;i++){box(c,390+i*65,245,55,82,i==keeperLane?RED:Color.argb(45,255,255,255),4);txt(c,""+(i+1),417+i*65,294,22,WHITE,true,Paint.Align.CENTER);}btn(c,"GÓC TRÁI",220,455,150,48,BLUE);btn(c,"Ở GIỮA",405,455,150,48,GREEN);btn(c,"GÓC PHẢI",590,455,150,48,PURPLE);txt(c,"Bàn thắng: "+arcadeScore+" / 5",480,145,16,GOLD,true,Paint.Align.CENTER);break;
            case "FARM":
                txt(c,"NÔNG TRẠI • GIEO HẠT VÀ THU HOẠCH",480,110,19,WHITE,true,Paint.Align.CENTER);for(int i=0;i<6;i++){float x=270+(i%3)*145,y=165+(i/3)*135;box(c,x,y,120,100,Color.rgb(135,90,54),12);if(farmCrop[i]==0)txt(c,"＋",x+60,y+62,34,WHITE,true,Paint.Align.CENTER);else txt(c,farmCrop[i]>=8?"🌾":"🌱",x+60,y+62,30,GOLD,true,Paint.Align.CENTER);}txt(c,"Gieo ô trống • Thu hoạch khi cây trưởng thành",480,480,15,WHITE,true,Paint.Align.CENTER);break;
            case "STRATEGY":
                txt(c,"CHIẾN THUẬT 3 ĐƯỜNG • TĂNG SỨC MẠNH ĐỘI",480,110,18,WHITE,true,Paint.Align.CENTER);for(int i=0;i<3;i++){box(c,180,155+i*92,600,72,Color.rgb(56,87,116),12);txt(c,"ĐƯỜNG "+(i+1),220,198+i*92,16,WHITE,true,Paint.Align.LEFT);box(c,350,180+i*92,Math.max(8,arcadeScore*3.9f),22,GREEN,10);btn(c,"TĂNG ĐỘI",650,169+i*92,110,42,PURPLE);}txt(c,"Tiến độ chung "+arcadeScore+"%",480,460,15,GOLD,true,Paint.Align.CENTER);break;
            case "TAG":
                txt(c,"COLOR TAG • THU THẬP 5 SAO, TRÁNH BỊ CHẠM",480,110,18,WHITE,true,Paint.Align.CENTER);box(c,160,140,640,320,Color.rgb(70,129,98),20);p.setColor(GOLD);for(int i=0;i<5;i++)if(!tagFound[i])c.drawCircle(240+(i*107)%510,190+(i*61)%205,10,p);p.setColor(BLUE);c.drawCircle(heroX,heroY,18,p);p.setColor(RED);c.drawCircle(tagEnemyX,tagEnemyY,20,p);btn(c,"◀",230,475,100,42,BLUE);btn(c,"▲",340,475,100,42,BLUE);btn(c,"▼",450,475,100,42,BLUE);btn(c,"▶",560,475,100,42,BLUE);txt(c,"Sao "+arcadeScore+"/5",480,140,15,GOLD,true,Paint.Align.CENTER);break;
            case "TYCOON":
                txt(c,"TOWN TYCOON • XÂY CỬA HÀNG VÀ TĂNG THU NHẬP",480,115,18,WHITE,true,Paint.Align.CENTER);box(c,300,165,360,230,Color.rgb(232,207,154),18);box(c,375,235,210,160,Color.rgb(245,230,192),8);Path roof=new Path();roof.moveTo(350,238);roof.lineTo(480,158);roof.lineTo(610,238);roof.close();p.setColor(RED);c.drawPath(roof,p);txt(c,"SHOP",480,300,28,DARK,true,Paint.Align.CENTER);txt(c,"Xu: "+coins,480,430,18,GOLD,true,Paint.Align.CENTER);btn(c,"THU +10",300,455,150,48,GREEN);btn(c,"NÂNG CẤP 50",510,455,170,48,PURPLE);break;
        }
    }
    private String arcadeTitle(){switch(arcadeType){case "PUZZLE":return "PUZZLE PARK";case "RUNNER":return "RUNNER TRAIL";case "RHYTHM":return "NHẠC HỘI";case "PET":return "PET VILLAGE";case "SPORT":return "SÂN THỂ THAO";case "FARM":return "FARM & TYCOON";case "STRATEGY":return "STRATEGY CASTLE";case "TAG":return "COLOR TAG ARENA";default:return "TOWN TYCOON";}}

    private void startGarden(){screen="GARDEN";sun=200;kills=0;spawn=1.2f;sunTick=4;paused=false;over=false;t=0;zombies.clear();bullets.clear();for(int i=0;i<5;i++)Arrays.fill(garden[i],null);}
    private void gardenTick(float d){t+=d;spawn-=d;sunTick-=d;if(sunTick<=0){sun+=25;sunTick=6;}if(spawn<=0&&zombies.size()<12&&kills<15){zombies.add(new Zombie(rng.nextInt(5)));spawn=Math.max(2.2f,5.8f-gardenLevel*.2f);}for(int row=0;row<5;row++)for(int col=0;col<9;col++){Plant a=garden[row][col];if(a==null)continue;a.cd-=d;if(a.type.equals("SUN")&&a.cd<=0){sun+=25;a.cd=8;}if(a.type.equals("PEA")&&a.cd<=0){boolean has=false;for(Zombie z:zombies)if(z.row==row&&z.x>160)has=true;if(has){bullets.add(new Bullet(row,180+col*64));a.cd=1.35f;}}}for(Bullet b:bullets)b.x+=260*d;Iterator<Bullet> bi=bullets.iterator();while(bi.hasNext()){Bullet b=bi.next();boolean hit=false;for(Zombie z:zombies)if(z.row==b.row&&Math.abs(z.x-b.x)<20){z.hp-=35;hit=true;break;}if(hit||b.x>800)bi.remove();}Iterator<Zombie> zi=zombies.iterator();while(zi.hasNext()){Zombie z=zi.next();int col=Math.max(0,Math.min(8,(int)((z.x-180)/64)));Plant a=garden[z.row][col];if(a!=null&&z.x<200+col*64+34){z.bite+=d;if(z.bite>.7f){a.hp-=15;z.bite=0;if(a.hp<=0)garden[z.row][col]=null;}}else z.x-=24*d;if(z.hp<=0){zi.remove();kills++;coins+=6;}else if(z.x<150){over=true;paused=true;}}if(kills>=15&&!over){over=true;gardenLevel=Math.min(9,gardenLevel+1);energy=Math.min(100,energy+5);earn(180,45);}}
    private void gardenScreen(Canvas c){drawSceneBackground(c,"GARDEN");box(c,0,0,W,68,Color.argb(180,13,34,52),0);btn(c,"‹",14,12,50,43,BLUE);txt(c,"GARDEN DEFENSE  •  MÀN "+gardenLevel,82,41,21,WHITE,true,Paint.Align.LEFT);txt(c,"☀ "+sun+"     Hạ "+kills+"/15",790,41,17,GOLD,true,Paint.Align.CENTER);box(c,12,82,142,360,Color.argb(220,20,43,66),15);String[] n={"SUN","PEA","NUT"};int[] cost={50,100,75},col={GOLD,GREEN,Color.rgb(155,108,69)};for(int i=0;i<3;i++){int yy=100+i*102;box(c,22,yy,122,88,plantPick.equals(n[i])?Color.rgb(255,235,176):Color.rgb(58,78,96),12);p.setColor(col[i]);c.drawCircle(54,yy+35,21,p);txt(c,n[i],89,yy+34,14,WHITE,true,Paint.Align.LEFT);txt(c,cost[i]+" ☀",89,yy+57,12,WHITE,false,Paint.Align.LEFT);}btn(c,paused?"TIẾP TỤC":"TẠM DỪNG",22,410,122,38,Color.rgb(82,103,123));for(int row=0;row<5;row++)for(int coln=0;coln<9;coln++){float x=170+coln*64,y=111+row*62;box(c,x,y,62,59,Color.argb(75,170,230,122),7);Plant a=garden[row][coln];if(a!=null){p.setColor(a.type.equals("SUN")?GOLD:a.type.equals("PEA")?GREEN:Color.rgb(155,109,69));c.drawCircle(x+31,y+30,22,p);txt(c,a.type.equals("SUN")?"☀":a.type.equals("PEA")?"●":"⬟",x+31,y+38,24,WHITE,true,Paint.Align.CENTER);}}for(Bullet b:bullets){p.setColor(Color.rgb(184,255,104));c.drawCircle(b.x,142+b.row*62,7,p);}for(Zombie z:zombies){p.setColor(Color.rgb(95,157,102));c.drawCircle(z.x,142+z.row*62,19,p);p.setColor(WHITE);c.drawCircle(z.x-7,136+z.row*62,4,p);c.drawCircle(z.x+7,136+z.row*62,4,p);}if(over)result(c,kills>=15?"CHIẾN THẮNG":"VƯỜN BỊ TRÀN","Hạ được "+kills+" quái",kills>=15);}
    
    private void startFish(){screen="FISH";fishPct=0;hooked=false;casting=false;reeling=false;over=false;t=0;fishWait=0;fishKg=10+rng.nextInt(91);fishX=600;}
    private void fishTick(float d){t+=d;fishX+=Math.sin(t*1.4)*14*d;fishY=300+(float)Math.cos(t)*9;if(casting){fishWait+=d;if(fishWait>2.2f){casting=false;hooked=true;}}if(hooked&&reeling)fishPct+=Math.max(1,(int)(d*(8+rod*2)));if(fishPct>=100){over=true;hooked=false;reeling=false;int reward=fishKg*(3+rod);dayFish++;energy=Math.max(0,energy-4);earn(reward,fishKg/2);}}
    private void fishScreen(Canvas c){drawSceneBackground(c,"FISH");box(c,0,0,W,68,Color.argb(170,8,37,68),0);btn(c,"‹",14,12,50,43,BLUE);txt(c,"CÂU CÁ VẠN CÂN",82,41,22,WHITE,true,Paint.Align.LEFT);txt(c,"Cần cấp "+rod+" • "+new String[]{"Sở Tâm","Bá Thường","Lão Ngô"}[character],775,40,15,WHITE,true,Paint.Align.CENTER);p.setColor(Color.rgb(255,243,190));p.setStrokeWidth(2.5f);c.drawLine(480,175,625,305,p);p.setColor(Color.rgb(244,94,83));c.drawCircle(625,305,8,p);p.setColor(Color.rgb(243,146,69));c.drawOval(fishX-34,fishY-14,fishX+34,fishY+14,p);p.setColor(WHITE);c.drawCircle(fishX+17,fishY-4,4,p);box(c,18,90,220,78,Color.argb(215,19,45,69),14);txt(c,"CÁ MỤC TIÊU",35,116,13,WHITE,true,Paint.Align.LEFT);txt(c,fishKg+" KG",35,151,27,GOLD,true,Paint.Align.LEFT);if(hooked){box(c,345,455,270,19,DARK,9);box(c,345,455,270*Math.min(1,fishPct/100f),19,GREEN,9);txt(c,"ĐANG KÉO "+fishPct+"%",480,445,13,WHITE,true,Paint.Align.CENTER);}if(!casting&&!hooked&&!over)btn(c,"🎣 THẢ CÂU",750,405,175,52,BLUE);if(casting)btn(c,"ĐỢI CÁ CẮN...",750,405,175,52,Color.GRAY);if(hooked)btn(c,"GIỮ KÉO!",750,405,175,52,GREEN);btn(c,"ĐỔI NHÂN VẬT",750,468,175,40,PURPLE);if(over)result(c,"CÂU THÀNH CÔNG!","Cá "+fishKg+" kg • Nhận "+(fishKg*(3+rod))+" xu",true);else txt(c,"Thả câu rồi chạm/giữ nút kéo để thu dây",470,518,14,WHITE,true,Paint.Align.CENTER);}
    
    private void startStudio(){screen="STUDIO";code.clear();String saved=save.getString("script","");if(!saved.isEmpty())code.addAll(Arrays.asList(saved.split("\\n")));if(code.isEmpty()){code.add("Khi bấm cờ xanh");code.add("Di chuyển 10 bước");code.add("Nói Xin chào");}studioX=770;studioRun=false;}
    private void studioScreen(Canvas c){drawSceneBackground(c,"STUDIO");box(c,0,0,W,68,Color.argb(195,13,29,52),0);btn(c,"‹",14,12,50,43,BLUE);txt(c,"SCRATCHBETTER STUDIO",82,41,22,WHITE,true,Paint.Align.LEFT);btn(c,studioRun?"DỪNG":"▶ CHẠY",755,12,105,43,studioRun?RED:GREEN);btn(c,"LƯU",870,12,75,43,BLUE);box(c,12,82,180,430,Color.argb(230,20,39,68),14);txt(c,"KHỐI LỆNH",28,108,16,WHITE,true,Paint.Align.LEFT);String[] b={"Di chuyển 10 bước","Xoay 15 độ","Nói Xin chào","Đợi 1 giây","Lặp lại 5 lần","Đổi màu","Tăng biến"};int[] colors={BLUE,PURPLE,GOLD,GREEN,RED,Color.MAGENTA,Color.rgb(173,119,63)};for(int i=0;i<7;i++)btn(c,b[i],23,121+i*49,158,40,colors[i]);box(c,205,82,470,430,Color.argb(225,25,42,63),14);txt(c,"KỊCH BẢN",225,109,16,WHITE,true,Paint.Align.LEFT);for(int i=0;i<code.size();i++){box(c,228,122+i*51,300,42,i==0?GREEN:BLUE,9);txt(c,code.get(i),244,149+i*51,14,WHITE,true,Paint.Align.LEFT);}btn(c,"XÓA CUỐI",230,443,142,42,RED);btn(c,"−",386,443,95,42,Color.GRAY);btn(c,"+",492,443,95,42,GREEN);box(c,690,82,258,430,Color.argb(225,20,40,64),14);txt(c,"SÂN KHẤU",710,109,16,WHITE,true,Paint.Align.LEFT);box(c,704,125,230,250,Color.rgb(194,227,237),12);p.setColor(GREEN);c.drawRect(704,312,934,375,p);p.setColor(GOLD);c.drawCircle(studioX-600,245,22,p);p.setColor(BLUE);rr.set(studioX-615,266,studioX-585,308);c.drawRoundRect(rr,8,8,p);txt(c,"Biến: "+variable,820,410,15,WHITE,true,Paint.Align.CENTER);txt(c,"Lắp các khối rồi bấm CHẠY",820,454,12,WHITE,false,Paint.Align.CENTER);}
    
    private void startTank(){screen="TANK";foes.clear();tankHp=3;tankPts=0;spawn=.5f;t=0;heroX=480;heroY=420;over=false;}
    private void tankTick(float d){t+=d;spawn-=d;if(spawn<=0){foes.add(new Foe(130+rng.nextInt(700),-30,65+rng.nextInt(50)));spawn=Math.max(.7f,2-t*.01f);}for(Foe f:foes)f.y+=f.s*d;Iterator<Foe>it=foes.iterator();while(it.hasNext()){Foe f=it.next();if(f.y>485){it.remove();if(Math.abs(f.x-heroX)<55){if(--tankHp<=0)over=true;}else{tankPts+=2;}}}}
    private void tankScreen(Canvas c){bg(c,Color.rgb(40,79,102),Color.rgb(54,98,74));header(c,"TANK ADVENTURES");for(int x=0;x<960;x+=64)c.drawLine(x,70,x,540,p);txt(c,"MẠNG "+tankHp+"  •  ĐIỂM "+tankPts,840,95,16,WHITE,true,Paint.Align.CENTER);p.setColor(GREEN);rr.set(heroX-28,heroY-24,heroX+28,heroY+24);c.drawRoundRect(rr,8,8,p);p.setColor(Color.rgb(43,91,60));rr.set(heroX-8,heroY-38,heroX+8,heroY+3);c.drawRoundRect(rr,5,5,p);for(Foe f:foes){p.setColor(RED);rr.set(f.x-21,f.y-18,f.x+21,f.y+18);c.drawRoundRect(rr,8,8,p);}btn(c,"◀",55,450,80,58,BLUE);btn(c,"▶",150,450,80,58,BLUE);btn(c,"NHẶT CỜ",810,444,110,64,GREEN);if(over)result(c,"XE TĂNG HẾT HP","Điểm: "+tankPts,false);}
    
    private void startHeist(){screen="HEIST";heistGems=0;heroX=180;heroY=430;guardX=760;over=false;heistWon=false;}
    private void heistScreen(Canvas c){bg(c,Color.rgb(38,43,69),Color.rgb(91,72,75));header(c,"FURNI HEIST");for(int row=0;row<5;row++)for(int col=0;col<9;col++)box(c,95+col*86,93+row*78,80,72,(row+col)%2==0?Color.rgb(65,72,94):Color.rgb(76,78,100),9);for(int i=0;i<3;i++){p.setColor(i<heistGems?Color.GRAY:GOLD);c.drawCircle(230+i*180,170+(i%2)*130,12,p);}p.setColor(GREEN);c.drawCircle(875,470,24,p);txt(c,"EXIT",875,475,10,WHITE,true,Paint.Align.CENTER);p.setColor(BLUE);c.drawCircle(heroX,heroY,17,p);txt(c,"K",heroX,heroY+6,15,WHITE,true,Paint.Align.CENTER);p.setColor(RED);c.drawCircle(guardX,430,19,p);txt(c,"!",guardX,437,20,WHITE,true,Paint.Align.CENTER);txt(c,"Đá quý "+heistGems+"/3 • Chạm nền để di chuyển",480,512,14,WHITE,true,Paint.Align.CENTER);if(over)result(c,heistWon?"THOÁT THÀNH CÔNG":"BỊ BẮT RỒI",heistWon?"+150 xu":"Hãy thử đường khác",heistWon);}
    

    private void cityTick(float d){
        cityClock+=d;
        if(cityJob&&Math.hypot((inCar?carX:cityX)-jobX,(inCar?carY:cityY)-jobY)<58){
            cityJob=false;earn(180,35);notice="Giao hàng thành công! +180 xu";
        }
    }
    private void startCity(){screen="CITY";inCar=false;cityClock=0;cityX=Math.max(100,Math.min(690,cityX));cityY=Math.max(150,Math.min(455,cityY));if(carX<80||carX>720){carX=280;carY=360;}persist();}
    private void startBuild(String backTo){screen="BUILD";buildReturn=backTo;eraseMode=false;selectedBlock=1;over=false;}
    private void cityBuilding(Canvas c,float x,float y,float w,float h,int color,String name){
        box(c,x+5,y+7,w,h,Color.argb(55,18,30,38),8);box(c,x,y,w,h,color,8);
        box(c,x+5,y+5,w-10,13,Color.argb(85,255,255,255),4);
        for(int row=0;row<2;row++)for(int col=0;col<3;col++){
            box(c,x+12+col*(w-28)/3,y+27+row*32,15,19,Color.rgb(126,190,211),3);
        }
        txt(c,name,x+w/2,y+h-7,10,WHITE,true,Paint.Align.CENTER);
    }
    private void cityCar(Canvas c,float x,float y,int color,boolean player){
        p.setColor(Color.rgb(35,43,52));rr.set(x-28,y-16,x+28,y+17);c.drawRoundRect(rr,8,8,p);
        p.setColor(color);rr.set(x-24,y-19,x+24,y+13);c.drawRoundRect(rr,9,9,p);
        p.setColor(Color.rgb(148,207,225));rr.set(x-11,y-15,x+13,y-3);c.drawRoundRect(rr,4,4,p);
        p.setColor(Color.rgb(245,245,226));c.drawRect(x-22,y+7,x-15,y+12,p);c.drawRect(x+15,y+7,x+22,y+12,p);
        if(player)txt(c,"K",x,y+4,11,WHITE,true,Paint.Align.CENTER);
    }
    private void cityNpc(Canvas c,float x,float y,int color){
        p.setColor(Color.argb(60,20,30,40));c.drawOval(x-10,y+10,x+10,y+15,p);
        p.setColor(color);rr.set(x-8,y-4,x+8,y+13);c.drawRoundRect(rr,5,5,p);
        p.setColor(Color.rgb(238,190,150));c.drawCircle(x,y-11,7,p);
    }
    private void cityScreen(Canvas c){
        drawSceneBackground(c,"CITY");
        // city blocks and sidewalks
        p.setColor(Color.rgb(171,174,165));c.drawRect(0,105,750,480,p);
        p.setColor(Color.rgb(72,78,85));c.drawRect(0,270,750,380,p);c.drawRect(330,105,415,480,p);
        p.setColor(Color.rgb(235,216,135));for(int i=0;i<8;i++){c.drawRect(30+i*92,321,75+i*92,328,p);c.drawRect(351,125+i*43,358,145+i*43,p);}
        p.setColor(Color.rgb(205,202,184));c.drawRect(0,250,750,270,p);c.drawRect(0,380,750,401,p);c.drawRect(310,105,330,480,p);c.drawRect(415,105,435,480,p);
        cityBuilding(c,35,115,120,120,Color.rgb(178,117,91),"CAFE");
        cityBuilding(c,185,112,110,116,Color.rgb(91,134,169),"SHOP");
        cityBuilding(c,470,110,120,124,Color.rgb(155,112,178),"HOTEL");
        cityBuilding(c,615,115,115,116,Color.rgb(198,151,86),"GARAGE");
        cityBuilding(c,30,414,150,55,Color.rgb(91,145,111),"PARK");
        cityBuilding(c,515,414,210,54,Color.rgb(170,135,97),"HOME");
        // crossings and parking spaces
        p.setColor(Color.argb(195,255,255,255));for(int i=0;i<7;i++){c.drawRect(300+i*17,276,309+i*17,309,p);c.drawRect(432+i*17,344,441+i*17,376,p);}
        // day/night overlay and street lamps
        if(cityClock%48>=24){p.setColor(Color.argb(68,10,19,45));c.drawRect(0,68,750,480,p);}
        for(int i=0;i<4;i++){float x=70+i*190;p.setColor(Color.rgb(71,76,79));c.drawRect(x,232,x+4,262,p);p.setColor(GOLD);c.drawCircle(x+2,230,8,p);}
        cityNpc(c,130+(float)Math.sin(cityClock)*18,290,Color.rgb(232,114,94));
        cityNpc(c,550+(float)Math.sin(cityClock*.8f)*20,395,Color.rgb(115,100,190));
        cityNpc(c,250+(float)Math.cos(cityClock*.6f)*12,394,Color.rgb(72,151,115));
        cityNpc(c,665+(float)Math.cos(cityClock*.7f)*16,250,Color.rgb(205,135,74));
        cityCar(c,220,345,Color.rgb(221,83,75),false);cityCar(c,490,292,Color.rgb(220,206,95),false);
        if(inCar)cityCar(c,carX,carY,Color.rgb(64,147,218),true);else cityNpc(c,cityX,cityY,Color.rgb(49,95,170));
        if(cityJob){p.setColor(GOLD);c.drawCircle(jobX,jobY,18,p);txt(c,"$",jobX,jobY+6,19,DARK,true,Paint.Align.CENTER);}
        header(c,"SUNPORT • CITY LIFE");
        box(c,14,78,224,92,Color.argb(220,18,36,57),12);
        txt(c,"THÀNH PHỐ MỞ",28,103,14,WHITE,true,Paint.Align.LEFT);
        txt(c,inCar?"Đang lái xe":"Đang đi bộ",28,128,13,Color.rgb(215,230,243),false,Paint.Align.LEFT);
        txt(c,cityJob?"Giao hàng: đến dấu $":"Tự do khám phá thành phố",28,151,11,GOLD,true,Paint.Align.LEFT);
        btn(c,inCar?"XUỐNG XE":"LÁI XE",765,82,174,40,BLUE);
        btn(c,cityJob?"ĐANG GIAO HÀNG":"NHẬN VIỆC +180",765,130,174,40,GREEN);
        btn(c,hasCar?"XE CỦA TÔI":"MUA XE 300",765,178,174,40,PURPLE);
        btn(c,hasHouse?"XÂY / VÀO NHÀ":"MUA NHÀ 450",765,226,174,40,GOLD);
        btn(c,"MUA VẬT LIỆU 100",765,274,174,40,Color.rgb(155,112,75));
        txt(c,"Việc làm • cửa hàng • gara • công viên",850,296,12,WHITE,true,Paint.Align.CENTER);
        txt(c,"Điều khiển",850,335,13,WHITE,true,Paint.Align.CENTER);
        btn(c,"▲",840,350,72,40,BLUE);btn(c,"◀",765,397,72,40,BLUE);btn(c,"▼",840,397,72,40,BLUE);btn(c,"▶",915,397,40,40,BLUE);
        box(c,14,480,720,42,Color.argb(205,18,36,57),10);
        txt(c,"Khám phá • lái xe • làm nhiệm vụ giao hàng • sở hữu nhà riêng",28,506,13,WHITE,true,Paint.Align.LEFT);
    }
    private void moveCity(int dx,int dy){
        float step=inCar?58:34;
        if(inCar){carX=Math.max(40,Math.min(720,carX+dx*step));carY=Math.max(100,Math.min(455,carY+dy*step));}
        else{cityX=Math.max(40,Math.min(720,cityX+dx*step));cityY=Math.max(100,Math.min(455,cityY+dy*step));}
        if(cityJob&&Math.hypot((inCar?carX:cityX)-jobX,(inCar?carY:cityY)-jobY)<58){cityJob=false;earn(180,35);notice="Giao hàng thành công! +180 xu";}
        persist();
    }

    private void startOnline(){screen="ONLINE";commentsOpen=false;feedIndex=Math.max(0,Math.min(4,feedIndex));}
    private void changeFeed(int step){feedIndex=(feedIndex+step+5)%5;commentsOpen=false;save.edit().putInt("feedIndex",feedIndex).apply();}
    private void feedArt(Canvas c,int index,float x,float y,float w,float h){
        c.save();Path clip=new Path();clip.addRoundRect(new RectF(x,y,x+w,y+h),18,18,Path.Direction.CW);c.clipPath(clip);
        if(index==0&&townMapArt!=null){p.setColor(Color.rgb(18,32,51));c.drawRect(x,y,x+w,y+h,p);p.setFilterBitmap(true);c.drawBitmap(townMapArt,null,new RectF(x+5,y+5,x+w-5,y+h-5),p);p.setFilterBitmap(false);c.restore();return;}
        int top=index==0?Color.rgb(49,91,145):index==1?Color.rgb(94,183,218):index==2?Color.rgb(130,197,139):index==3?Color.rgb(105,155,196):Color.rgb(57,65,110);
        int bottom=index==0?Color.rgb(246,151,116):index==1?Color.rgb(25,112,145):index==2?Color.rgb(54,139,75):index==3?Color.rgb(108,166,111):Color.rgb(145,83,173);
        p.setShader(new LinearGradient(x,y,x+w,y+h,top,bottom,Shader.TileMode.CLAMP));c.drawRect(x,y,x+w,y+h,p);p.setShader(null);
        if(index==0){
            p.setColor(Color.rgb(255,213,133));c.drawCircle(x+w*.75f,y+h*.18f,30,p);
            float[] heights={.42f,.30f,.50f,.36f,.60f,.43f,.54f};
            for(int i=0;i<heights.length;i++){float bx=x+12+i*49,by=y+h*(.68f-heights[i]*.55f);box(c,bx,by,39,y+h*.75f-by,Color.rgb(37+i*3,55+i*2,83+i*2),4);for(int r=0;r<3;r++)for(int q=0;q<2;q++){p.setColor(Color.rgb(255,210,120));c.drawRect(bx+7+q*17,by+10+r*16,bx+13+q*17,by+17+r*16,p);}}
            p.setColor(Color.rgb(55,61,69));c.drawRect(x,y+h*.77f,x+w,y+h,p);p.setColor(Color.rgb(245,207,115));for(int i=0;i<5;i++)c.drawRect(x+25+i*75,y+h*.875f,x+55+i*75,y+h*.89f,p);
            p.setColor(Color.rgb(225,79,70));rr.set(x+w*.42f,y+h*.74f,x+w*.72f,y+h*.84f);c.drawRoundRect(rr,12,12,p);p.setColor(Color.rgb(41,49,61));c.drawCircle(x+w*.48f,y+h*.845f,10,p);c.drawCircle(x+w*.66f,y+h*.845f,10,p);
        }else if(index==1){
            p.setColor(Color.rgb(55,143,125));Path hill=new Path();hill.moveTo(x,y+h*.46f);hill.cubicTo(x+w*.25f,y+h*.22f,x+w*.38f,y+h*.44f,x+w*.58f,y+h*.35f);hill.cubicTo(x+w*.78f,y+h*.23f,x+w*.9f,y+h*.4f,x+w,y+h*.3f);hill.lineTo(x+w,y+h*.67f);hill.lineTo(x,y+h*.67f);hill.close();c.drawPath(hill,p);
            p.setColor(Color.rgb(31,128,164));c.drawRect(x,y+h*.48f,x+w,y+h,p);p.setColor(Color.rgb(92,198,210));for(int i=0;i<7;i++)c.drawLine(x+15+i*47,y+h*(.58f+(i%3)*.06f),x+42+i*47,y+h*(.58f+(i%3)*.06f),p);
            p.setColor(Color.rgb(244,181,76));c.drawCircle(x+w*.76f,y+h*.18f,23,p);
            p.setColor(Color.rgb(245,184,89));Path fish=new Path();fish.moveTo(x+w*.22f,y+h*.69f);fish.quadTo(x+w*.36f,y+h*.59f,x+w*.51f,y+h*.69f);fish.quadTo(x+w*.36f,y+h*.79f,x+w*.22f,y+h*.69f);fish.close();c.drawPath(fish,p);fish.reset();fish.moveTo(x+w*.5f,y+h*.69f);fish.lineTo(x+w*.59f,y+h*.62f);fish.lineTo(x+w*.59f,y+h*.76f);fish.close();c.drawPath(fish,p);
            p.setColor(Color.rgb(72,59,47));p.setStrokeWidth(5);c.drawLine(x+w*.78f,y+h*.32f,x+w*.53f,y+h*.57f,p);p.setStrokeWidth(2);p.setColor(WHITE);c.drawLine(x+w*.53f,y+h*.57f,x+w*.48f,y+h*.72f,p);p.setColor(Color.rgb(255,126,93));c.drawCircle(x+w*.48f,y+h*.72f,5,p);
        }else if(index==2){
            p.setColor(Color.rgb(42,133,67));c.drawRect(x,y+h*.65f,x+w,y+h,p);p.setColor(Color.rgb(102,176,79));for(int i=0;i<8;i++)c.drawCircle(x+i*52,y+h*.72f,28,p);
            for(int i=0;i<4;i++){float fx=x+48+i*84,fy=y+h*(.49f+(i%2)*.08f);p.setColor(Color.rgb(57,117,58));c.drawRect(fx-4,fy+13,fx+4,y+h*.75f,p);p.setColor(i%2==0?Color.rgb(255,206,65):Color.rgb(245,133,155));for(int q=0;q<6;q++){double a=q*Math.PI/3;c.drawCircle(fx+(float)Math.cos(a)*17,fy+(float)Math.sin(a)*17,9,p);}p.setColor(Color.rgb(255,238,145));c.drawCircle(fx,fy,10,p);}
            p.setColor(Color.rgb(255,239,173));c.drawCircle(x+w*.78f,y+h*.18f,24,p);
            p.setColor(Color.rgb(255,255,255));for(int i=0;i<8;i++)c.drawCircle(x+24+i*43,y+h*(.17f+(i%3)*.05f),2,p);
        }else if(index==3){
            p.setColor(Color.rgb(102,156,110));Path hills=new Path();hills.moveTo(x,y+h*.7f);hills.quadTo(x+w*.4f,y+h*.35f,x+w*.63f,y+h*.7f);hills.quadTo(x+w*.84f,y+h*.44f,x+w,y+h*.66f);hills.lineTo(x+w,y+h);hills.lineTo(x,y+h);hills.close();c.drawPath(hills,p);
            float bx=x+w*.25f,by=y+h*.39f;p.setColor(Color.rgb(177,116,73));c.drawRect(bx,by+58,bx+175,by+180,p);p.setColor(Color.rgb(209,149,91));Path roof=new Path();roof.moveTo(bx-18,by+60);roof.lineTo(bx+85,by-20);roof.lineTo(bx+193,by+60);roof.close();c.drawPath(roof,p);
            p.setColor(Color.rgb(94,164,190));c.drawRect(bx+18,by+78,bx+55,by+112,p);c.drawRect(bx+120,by+78,bx+158,by+112,p);p.setColor(Color.rgb(95,61,44));c.drawRect(bx+72,by+110,bx+105,by+180,p);
            p.setColor(Color.rgb(74,129,69));for(int i=0;i<6;i++)c.drawRect(x+i*62,y+h*.83f,x+i*62+58,y+h*.91f,p);p.setColor(Color.rgb(255,255,255));c.drawCircle(x+w*.78f,y+h*.18f,22,p);
        }else{
            p.setColor(Color.rgb(43,47,84));c.drawRoundRect(x+22,y+70,x+w-22,y+h-65,17,17,p);
            p.setColor(Color.rgb(83,94,145));c.drawRect(x+38,y+92,x+w-38,y+h-88,p);
            int[] cc={Color.rgb(255,191,64),Color.rgb(82,206,157),Color.rgb(107,169,255),Color.rgb(219,112,177)};
            for(int i=0;i<4;i++){box(c,x+48+(i%2)*116,y+112+(i/2)*105,91,75,cc[i],12);txt(c,i==0?"MOVE":i==1?"LOOP":i==2?"PLAY":"CREATE",x+93+(i%2)*116,y+156+(i/2)*105,13,WHITE,true,Paint.Align.CENTER);}
            p.setColor(Color.rgb(244,193,146));c.drawCircle(x+w*.5f,y+h*.8f,22,p);
        }
        c.restore();
    }
    private void onlineScreen(Canvas c){
        bg(c,Color.rgb(13,20,32),Color.rgb(26,37,58));header(c,"ONLINE • VIDEO NGẮN");
        String[] names={"@sunport.city","@fishing.world","@garden.defense","@pixel.builder","@scratch.studio"};
        String[] captions={"Dạo một vòng Sunport City lúc hoàng hôn 🌆","Một buổi câu cá cực chill bên hồ 🎣","Khu vườn đầy màu sắc của mình 🌻","Ngôi nhà khối đầu tiên đã hoàn thành 🧱","Thử nghiệm game mới trong xưởng sáng tạo 🎮"};
        String[] tags={"#SunportCity  #GameLife","#Fishing  #Chill","#GardenDefense  #Plants","#BlockBuild  #Creative","#Scratchbetter  #GameDev"};
        box(c,250,70,390,430,Color.rgb(8,13,23),20);feedArt(c,feedIndex,260,80,370,410);
        box(c,270,385,350,95,Color.argb(185,7,15,27),12);
        txt(c,names[feedIndex],290,411,16,WHITE,true,Paint.Align.LEFT);txt(c,captions[feedIndex],290,438,13,WHITE,false,Paint.Align.LEFT);txt(c,tags[feedIndex],290,461,11,Color.rgb(190,220,255),false,Paint.Align.LEFT);
        box(c,34,138,190,270,Color.argb(195,22,34,52),16);
        txt(c,"BẢNG TIN",52,172,17,GOLD,true,Paint.Align.LEFT);txt(c,"ẢNH & VIDEO",52,203,14,WHITE,true,Paint.Align.LEFT);
        txt(c,"Bài "+(feedIndex+1)+" / 5",52,246,14,Color.rgb(193,218,245),false,Paint.Align.LEFT);
        txt(c,"Vuốt lên để xem",52,291,13,WHITE,false,Paint.Align.LEFT);txt(c,"bài tiếp theo",52,312,13,WHITE,false,Paint.Align.LEFT);
        txt(c,"Vuốt xuống để",52,350,13,WHITE,false,Paint.Align.LEFT);txt(c,"quay lại bài trước",52,371,13,WHITE,false,Paint.Align.LEFT);
        btn(c,"♥  THÍCH  "+feedLikes[feedIndex],690,300,235,48,feedLiked[feedIndex]?RED:Color.rgb(69,85,110));
        btn(c,"BÌNH LUẬN",690,360,235,48,BLUE);btn(c,"CHIA SẺ",690,420,235,48,PURPLE);
        if(commentsOpen){box(c,675,105,260,176,Color.rgb(30,45,66),15);txt(c,"BÌNH LUẬN MẪU",695,134,14,GOLD,true,Paint.Align.LEFT);txt(c,"@minigame: Ảnh đẹp quá!",695,169,12,WHITE,false,Paint.Align.LEFT);txt(c,"@player02: Game hay đó!",695,199,12,WHITE,false,Paint.Align.LEFT);txt(c,"@builder: Chờ bài tiếp theo",695,229,12,WHITE,false,Paint.Align.LEFT);txt(c,"Chạm BÌNH LUẬN để đóng",695,257,10,Color.rgb(192,209,228),false,Paint.Align.LEFT);}
        txt(c,"FEED MẪU • CHƯA KẾT NỐI MÁY CHỦ",480,526,12,Color.rgb(165,186,211),true,Paint.Align.CENTER);
    }

    private void buildScreen(Canvas c){
        drawSceneBackground(c,"BUILD");
        header(c,"XÂY NHÀ KIỂU KHỐI");
        if(!hasHouse){
            box(c,240,130,480,270,Color.argb(238,22,43,63),20);
            txt(c,"MUA LÔ ĐẤT RIÊNG",480,190,25,WHITE,true,Paint.Align.CENTER);
            txt(c,"Sở hữu khu đất để xây ngôi nhà của bạn",480,235,16,WHITE,false,Paint.Align.CENTER);
            txt(c,"Giá 450 xu • lưu nhà vĩnh viễn trên máy",480,268,14,GOLD,true,Paint.Align.CENTER);
            btn(c,"MUA ĐẤT 450 XU",350,310,260,55,GREEN);
            return;
        }
        txt(c,"GỖ "+wood+"    ĐÁ "+stone+"    KÍNH "+glass+"    Khối đã đặt "+blocks,420,91,16,WHITE,true,Paint.Align.CENTER);
        txt(c,"Chạm ô để đặt • bật PHÁ để thu lại vật liệu",420,111,12,WHITE,false,Paint.Align.CENTER);
        final int x0=65,y0=128,tw=48,th=43;
        int[] colors={Color.TRANSPARENT,Color.rgb(151,103,62),Color.rgb(126,132,139),Color.rgb(112,190,221),Color.rgb(173,81,68),Color.rgb(71,150,75),Color.rgb(125,77,48)};
        for(int row=0;row<8;row++)for(int col=0;col<14;col++){
            int idx=row*14+col;float x=x0+col*tw,y=y0+row*th;
            box(c,x,y,44,39,row==7?Color.rgb(126,169,83):Color.argb(85,240,250,255),3);
            int type=houseBlocks[idx];
            if(type>0){
                box(c,x+2,y+2,40,35,colors[type],3);
                if(type==1||type==4){p.setColor(Color.argb(75,35,23,17));c.drawLine(x+3,y+13,x+41,y+13,p);c.drawLine(x+3,y+25,x+41,y+25,p);}
                if(type==2){p.setColor(Color.argb(70,255,255,255));c.drawLine(x+5,y+11,x+39,y+11,p);c.drawLine(x+8,y+25,x+35,y+25,p);}
                if(type==3){p.setColor(Color.argb(145,255,255,255));c.drawLine(x+8,y+5,x+8,y+31,p);c.drawLine(x+28,y+5,x+28,y+31,p);}
                if(type==5){p.setColor(Color.rgb(43,112,53));c.drawCircle(x+12,y+13,5,p);c.drawCircle(x+28,y+24,7,p);}
                if(type==6){box(c,x+11,y+4,22,31,Color.rgb(102,63,42),2);p.setColor(GOLD);c.drawCircle(x+28,y+21,2,p);}
            }
        }
        txt(c,"VẬT LIỆU",864,104,13,WHITE,true,Paint.Align.CENTER);
        String[] names={"GỖ","ĐÁ","KÍNH","GẠCH","LÁ","CỬA"};
        int[] palette={1,2,3,4,5,6};
        for(int i=0;i<6;i++){int type=palette[i];int y=116+i*49;box(c,790,y,150,42,selectedBlock==type?Color.rgb(255,235,164):Color.rgb(31,58,79),8);p.setColor(colors[type]);c.drawRect(800,y+9,824,y+33,p);txt(c,names[i],838,y+27,14,selectedBlock==type?DARK:WHITE,true,Paint.Align.LEFT);}
        btn(c,eraseMode?"ĐANG PHÁ":"PHÁ KHỐI",790,416,150,40,eraseMode?RED:Color.rgb(87,104,120));
        btn(c,"CHẾ TẠO KÍNH",790,464,150,40,PURPLE);
        box(c,65,482,690,31,Color.argb(195,18,40,59),8);
        txt(c,"Mẹo: Dựng tường, cửa và mái theo ý thích. Nhà được tự động lưu.",410,503,12,WHITE,false,Paint.Align.CENTER);
    }
    private void placeHouseBlock(int idx){
        if(idx<0||idx>=houseBlocks.length)return;
        int old=houseBlocks[idx];
        if(eraseMode){
            if(old>0){houseBlocks[idx]=0;if(old==1||old==5||old==6)wood++;else if(old==3)glass++;else stone++;}
        }else if(old==0){
            if(selectedBlock==1||selectedBlock==5||selectedBlock==6){if(wood<=0){notice="Không đủ gỗ";return;}wood--;}
            else if(selectedBlock==2||selectedBlock==4){if(stone<=0){notice="Không đủ đá";return;}stone--;}
            else {if(glass<=0){notice="Không đủ kính";return;}glass--;}
            houseBlocks[idx]=(byte)selectedBlock;
        }
        blocks=0;for(byte v:houseBlocks)if(v>0)blocks++;
        persist();
    }
    private void craftGlass(){
        if(wood>=2&&stone>=1){wood-=2;stone--;glass+=3;persist();notice="Chế tạo được 3 kính";}
        else notice="Cần 2 gỗ và 1 đá để chế tạo kính";
    }

    private void startSurvival(){startBuild("WORLD");}
    private void survivalScreen(Canvas c){buildScreen(c);}
    
    private void startRace(){screen="RACE";foes.clear();raceLane=1;raceTime=0;spawn=.7f;t=0;over=false;}
    private void raceTick(float d){t+=d;raceTime=(int)t;spawn-=d;if(spawn<=0){foes.add(new Foe(310+rng.nextInt(3)*170,-25,135+rng.nextInt(55)));spawn=1;}Iterator<Foe>i=foes.iterator();while(i.hasNext()){Foe f=i.next();f.y+=f.s*d;if(f.y>500)i.remove();else if(Math.abs(f.x-(310+raceLane*170))<45&&Math.abs(f.y-410)<60)over=true;}}
    private void raceScreen(Canvas c){drawSceneBackground(c,"RACE");p.setColor(Color.argb(55,12,20,32));c.drawRect(0,0,W,H,p);header(c,"ĐUA XE");p.setColor(Color.rgb(52,57,63));rr.set(240,72,760,540);c.drawRoundRect(rr,12,12,p);p.setColor(WHITE);for(int y=75;y<540;y+=70){c.drawRect(409,y,414,y+34,p);c.drawRect(579,y,584,y+34,p);}float x=310+raceLane*170;p.setColor(BLUE);rr.set(x-28,382,x+28,454);c.drawRoundRect(rr,11,11,p);for(Foe f:foes){p.setColor(RED);rr.set(f.x-27,f.y-36,f.x+27,f.y+36);c.drawRoundRect(rr,10,10,p);}txt(c,"Sống sót "+raceTime+" giây",480,110,17,WHITE,true,Paint.Align.CENTER);btn(c,"◀",60,448,100,58,BLUE);btn(c,"▶",175,448,100,58,BLUE);if(over)result(c,"VA CHẠM!","Sống sót "+raceTime+" giây",false);}
    private void miniScreen(Canvas c){bg(c,Color.rgb(121,103,203),Color.rgb(67,105,164));header(c,"MINI GAME • PHẢN XẠ");txt(c,"CHẠM CÁC NGÔI SAO",480,155,28,WHITE,true,Paint.Align.CENTER);txt(c,"Điểm: "+miniScore,480,198,19,GOLD,true,Paint.Align.CENTER);for(int i=0;i<8;i++){float x=155+(i%4)*220,y=245+(i/4)*115;box(c,x,y,150,78,i%2==0?GOLD:GREEN,17);txt(c,"★",x+75,y+53,38,WHITE,true,Paint.Align.CENTER);}txt(c,"Chạm ô sao để ghi điểm",480,510,15,WHITE,true,Paint.Align.CENTER);}

    private void shopScreen(Canvas c){bg(c,Color.rgb(105,151,213),Color.rgb(72,86,139));header(c,"CỬA HÀNG");box(c,100,92,760,390,Color.argb(225,22,42,66),18);txt(c,"NÂNG CẤP DÙNG CHUNG",140,130,20,WHITE,true,Paint.Align.LEFT);shopRow(c,150,"Cần câu cấp "+rod,"Câu cá khỏe hơn",rod*250,"NÂNG CẤP");shopRow(c,245,"Năng lượng +25","Chơi thêm các màn",150,"MUA");shopRow(c,340,"Hộp kim cương","Nhận 5 kim cương",300,"MUA");}
    private void shopRow(Canvas c,float y,String title,String sub,int cost,String b){box(c,130,y,700,78,Color.rgb(43,67,94),13);txt(c,title,155,y+29,17,WHITE,true,Paint.Align.LEFT);txt(c,sub,155,y+53,12,WHITE,false,Paint.Align.LEFT);btn(c,b+" • "+cost,640,y+16,170,46,GREEN);}
    private void bagScreen(Canvas c){bg(c,Color.rgb(82,145,186),Color.rgb(48,88,124));header(c,"KHO ĐỒ");box(c,110,98,740,360,Color.argb(220,21,41,63),16);String[] it={"Cần câu cấp "+rod,"Nhân vật: "+new String[]{"Sở Tâm","Bá Thường","Lão Ngô"}[character],"Gỗ: "+wood,"Đá: "+stone,"Huy hiệu: "+gardenLevel};for(int i=0;i<it.length;i++){float x=150+(i%3)*220,y=145+(i/3)*125;box(c,x,y,190,90,Color.rgb(51,84,111),14);txt(c,"▣",x+95,y+35,23,GOLD,true,Paint.Align.CENTER);txt(c,it[i],x+95,y+66,14,WHITE,true,Paint.Align.CENTER);}btn(c,"ĐỔI NHÂN VẬT",385,395,190,45,PURPLE);}
    private void taskScreen(Canvas c){bg(c,Color.rgb(82,158,176),Color.rgb(66,105,142));header(c,"NHIỆM VỤ & THÀNH TÍCH");box(c,110,96,740,360,Color.argb(220,21,42,62),16);txt(c,"NHIỆM VỤ HẰNG NGÀY",145,134,19,WHITE,true,Paint.Align.LEFT);txt(c,"Hoàn thành "+dayFish+" lượt câu cá",150,190,17,WHITE,true,Paint.Align.LEFT);txt(c,"Phần thưởng: 100 xu",150,216,13,GOLD,false,Paint.Align.LEFT);btn(c,"NHẬN",685,165,120,48,GREEN);txt(c,"Thắng 1 màn Garden Defense",150,278,17,WHITE,true,Paint.Align.LEFT);txt(c,"Phần thưởng: 180 xu + XP",150,304,13,GOLD,false,Paint.Align.LEFT);txt(c,"Chơi 1 mini game",150,360,17,WHITE,true,Paint.Align.LEFT);txt(c,"Phần thưởng: 50 xu",150,386,13,GOLD,false,Paint.Align.LEFT);}
    private void settingsScreen(Canvas c){bg(c,Color.rgb(75,109,153),Color.rgb(42,59,92));header(c,"CÀI ĐẶT");box(c,180,110,600,300,Color.argb(220,20,39,61),18);txt(c,"CHAT LGBT GAME",480,165,26,WHITE,true,Paint.Align.CENTER);txt(c,"Bản đồ offline • Online Feed dùng bài mẫu trong game",480,208,14,WHITE,false,Paint.Align.CENTER);btn(c,"LÀM MỚI THÔNG BÁO",350,250,260,46,BLUE);btn(c,"VỀ SẢNH",350,315,260,46,GREEN);}
    private void result(Canvas c,String title,String sub,boolean win){p.setColor(Color.argb(185,9,19,32));c.drawRect(0,0,W,H,p);box(c,260,170,440,210,Color.rgb(29,48,70),20);txt(c,title,480,220,25,win?GOLD:WHITE,true,Paint.Align.CENTER);txt(c,sub,480,258,15,WHITE,false,Paint.Align.CENTER);btn(c,"CHƠI LẠI",310,294,150,48,GREEN);btn(c,"VỀ SẢNH",500,294,150,48,BLUE);}

    @Override public boolean onTouchEvent(MotionEvent e){float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;if(e.getAction()==MotionEvent.ACTION_DOWN){touchStartX=x;touchStartY=y;if(!screen.equals("ONLINE"))touch(x,y);return true;}if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){reeling=false;if(screen.equals("ONLINE")&&e.getAction()==MotionEvent.ACTION_UP){float dx=x-touchStartX,dy=y-touchStartY;if(Math.abs(dy)>45&&Math.abs(dy)>Math.abs(dx))changeFeed(dy<0?1:-1);else touch(x,y);}return true;}return true;}
    private boolean hit(float x,float y,float a,float b,float w,float h){return x>=a&&x<=a+w&&y>=b&&y<=b+h;}
    private void touch(float x,float y){
        if(screen.equals("CUTSCENE")){if(hit(x,y,715,454,200,55))launchLandmark(cutsceneLandmark);invalidate();return;}
        if(screen.equals("WORLD")||screen.equals("HUB")){
            if(hit(x,y,71,388,54,35))queueWorldStep(0,-280);
            else if(hit(x,y,20,428,47,39))queueWorldStep(-280,0);
            else if(hit(x,y,71,472,54,35))queueWorldStep(0,280);
            else if(hit(x,y,129,428,47,39))queueWorldStep(280,0);
            else if(y<62){
                if(hit(x,y,550,10,72,41))startOnline();
                else if(hit(x,y,630,10,70,41))screen="SHOP";
                else if(hit(x,y,706,10,58,41))screen="BAG";
                else if(hit(x,y,770,10,105,41))screen="TASK";
                else if(hit(x,y,883,10,62,41))screen="SETTINGS";
            }else if(nearby>=0&&hit(x,y,825,478,108,50)){
                enterLandmark(landmarks[nearby]);
            }else if(y>65&&y<465){
                float wx=x-cameraX(),wy=y-cameraY();
                targetX=Math.max(45,Math.min(WORLD_W-45,wx));targetY=Math.max(70,Math.min(WORLD_H-45,wy));moving=true;
            }
            persist();invalidate();return;
        }
        if(screen.equals("CITY")){
            if(hit(x,y,14,12,50,43)){back();return;}
            if(hit(x,y,765,82,174,40)){if(hasCar)inCar=!inCar;else notice="Mua xe ở showroom trước nhé";}
            else if(hit(x,y,765,130,174,40)){if(!cityJob){cityJob=true;jobX=560;jobY=205;notice="Đã nhận chuyến giao hàng. Tìm dấu $!";}else notice="Bạn đang có đơn giao hàng";}
            else if(hit(x,y,765,178,174,40)){if(!hasCar){if(coins>=300){coins-=300;hasCar=true;carX=280;carY=360;notice="Đã mua xe riêng!";}else notice="Cần 300 xu để mua xe";}else{carX=cityX;carY=cityY;inCar=true;}}
            else if(hit(x,y,765,226,174,40)){if(hasHouse)startBuild("CITY");else if(coins>=450){coins-=450;hasHouse=true;persist();startBuild("CITY");}else notice="Cần 450 xu để mua nhà";}
            else if(hit(x,y,765,274,174,40)){if(coins>=100){coins-=100;wood+=8;stone+=4;glass+=2;notice="Đã mua vật liệu xây nhà";persist();}else notice="Cần 100 xu để mua vật liệu";}
            else if(hit(x,y,840,350,72,40))moveCity(0,-1);
            else if(hit(x,y,765,397,72,40))moveCity(-1,0);
            else if(hit(x,y,840,397,72,40))moveCity(0,1);
            else if(hit(x,y,915,397,40,40))moveCity(1,0);
            else if(y>110&&y<470&&x<750){if(inCar){carX=x;carY=y;}else{cityX=x;cityY=y;}if(cityJob&&Math.hypot((inCar?carX:cityX)-jobX,(inCar?carY:cityY)-jobY)<58){cityJob=false;earn(180,35);}}
            persist();invalidate();return;
        }
        if(screen.equals("ONLINE")){
            if(hit(x,y,690,300,235,48)){feedLiked[feedIndex]=!feedLiked[feedIndex];feedLikes[feedIndex]=Math.max(0,feedLikes[feedIndex]+(feedLiked[feedIndex]?1:-1));save.edit().putBoolean("feedLiked"+feedIndex,feedLiked[feedIndex]).putInt("feedLikes"+feedIndex,feedLikes[feedIndex]).apply();}
            else if(hit(x,y,690,360,235,48))commentsOpen=!commentsOpen;
            else if(hit(x,y,690,420,235,48))notice="Đã sao chép liên kết bài viết mẫu";
            else if(hit(x,y,55,430,150,48))changeFeed(-1);
            else if(hit(x,y,755,485,170,40))changeFeed(1);
            invalidate();return;
        }
        if(screen.equals("BUILD")){
            if(hit(x,y,14,12,50,43)){back();return;}
            if(!hasHouse){
                if(hit(x,y,350,310,260,55)){if(coins>=450){coins-=450;hasHouse=true;notice="Đã sở hữu lô đất!";persist();}else notice="Bạn cần 450 xu để mua đất";}
            }else{
                if(hit(x,y,790,416,150,40))eraseMode=!eraseMode;
                else if(hit(x,y,790,464,150,40))craftGlass();
                else if(x>=790&&x<=940&&y>=116&&y<410){int idx=(int)((y-116)/49);if(idx>=0&&idx<6)selectedBlock=idx+1;eraseMode=false;}
                else if(x>=65&&x<65+14*48&&y>=128&&y<128+8*43){int col=(int)((x-65)/48),row=(int)((y-128)/43);placeHouseBlock(row*14+col);}
            }
            persist();invalidate();return;
        }
        if(hit(x,y,14,12,50,43)){back();return;}
        if(screen.equals("GARDEN")){if(over){if(hit(x,y,300,285,170,65))startGarden();else if(hit(x,y,490,285,170,65))back();return;}if(hit(x,y,22,100,122,88))plantPick="SUN";else if(hit(x,y,22,202,122,88))plantPick="PEA";else if(hit(x,y,22,304,122,88))plantPick="NUT";else if(hit(x,y,22,410,122,38))paused=!paused;else if(x>=170&&x<746&&y>=111&&y<421){int col=(int)((x-170)/64),row=(int)((y-111)/62),cost=plantPick.equals("SUN")?50:plantPick.equals("PEA")?100:75;if(garden[row][col]==null&&sun>=cost){sun-=cost;garden[row][col]=new Plant(plantPick);}}}
        else if(screen.equals("FISH")){if(over){if(hit(x,y,300,285,170,65))startFish();else if(hit(x,y,490,285,170,65))back();return;}if(hit(x,y,750,405,175,52)&&!casting&&!hooked){casting=true;fishWait=0;}else if(hit(x,y,750,405,175,52)&&hooked){reeling=true;fishPct=Math.min(100,fishPct+10);}else if(hit(x,y,750,468,175,40)){character=(character+1)%3;persist();}}
        else if(screen.equals("STUDIO")){if(hit(x,y,755,12,105,43))studioRun=!studioRun;else if(hit(x,y,870,12,75,43)){StringBuilder b=new StringBuilder();for(String s:code){if(b.length()>0)b.append('\n');b.append(s);}save.edit().putString("script",b.toString()).apply();notice="Đã lưu kịch bản";}else if(hit(x,y,23,121,158,40))addCode("Di chuyển 10 bước");else if(hit(x,y,23,170,158,40))addCode("Xoay 15 độ");else if(hit(x,y,23,219,158,40))addCode("Nói Xin chào");else if(hit(x,y,23,268,158,40))addCode("Đợi 1 giây");else if(hit(x,y,23,317,158,40))addCode("Lặp lại 5 lần");else if(hit(x,y,23,366,158,40))addCode("Đổi màu");else if(hit(x,y,23,415,158,40))addCode("Tăng biến");else if(hit(x,y,230,443,142,42)&&code.size()>1)code.remove(code.size()-1);else if(hit(x,y,386,443,95,42))variable=Math.max(0,variable-1);else if(hit(x,y,492,443,95,42))variable++;}
        else if(screen.equals("TANK")){if(over){if(hit(x,y,300,285,170,65))startTank();else if(hit(x,y,490,285,170,65))back();return;}if(hit(x,y,55,450,80,58))heroX=Math.max(280,heroX-40);else if(hit(x,y,150,450,80,58))heroX=Math.min(720,heroX+40);else if(hit(x,y,810,444,110,64)){tankPts++;for(Iterator<Foe>i=foes.iterator();i.hasNext();){Foe f=i.next();if(Math.abs(f.x-heroX)<75&&f.y<heroY){i.remove();tankPts+=10;earn(3,2);break;}}}}
        else if(screen.equals("HEIST")){if(over){if(hit(x,y,300,285,170,65))startHeist();else if(hit(x,y,490,285,170,65))back();return;}heroX=Math.max(105,Math.min(865,x));heroY=Math.max(100,Math.min(490,y));if(Math.abs(heroX-230)<40&&Math.abs(heroY-170)<42)heistGems=Math.max(heistGems,1);if(Math.abs(heroX-410)<40&&Math.abs(heroY-300)<42)heistGems=Math.max(heistGems,2);if(Math.abs(heroX-590)<40&&Math.abs(heroY-170)<42)heistGems=3;if(heistGems>=3&&heroX>830&&heroY>420&&!over){over=true;heistWon=true;earn(150,30);}}
        else if(screen.equals("SURVIVAL")){if(hit(x,y,840,135,92,48)){wood+=2;}else if(hit(x,y,840,197,92,48)){stone+=2;}else if(hit(x,y,840,259,92,48)){buildMode=true;}else if(hit(x,y,840,321,92,48)){if(wood>=4){wood-=4;stone+=3;}}else if(x>=150&&x<822&&y>=115&&y<495){int col=(int)((x-150)/84),row=(int)((y-115)/76),i=row*8+col;if(buildMode&&!blocksPlaced[i]&&wood>=2&&stone>=1){wood-=2;stone--;blocksPlaced[i]=true;blocks++;buildMode=false;}else if(blocksPlaced[i]){blocksPlaced[i]=false;blocks--;wood++;}}}
        else if(screen.equals("RACE")){if(over){if(hit(x,y,300,285,170,65))startRace();else if(hit(x,y,490,285,170,65))back();return;}if(hit(x,y,60,448,100,58))raceLane=Math.max(0,raceLane-1);else if(hit(x,y,175,448,100,58))raceLane=Math.min(2,raceLane+1);}
        else if(screen.equals("MINI")){if(hit(x,y,155,245,150,78)||hit(x,y,375,245,150,78)||hit(x,y,595,245,150,78)||hit(x,y,815,245,120,78)||hit(x,y,155,360,150,78)||hit(x,y,375,360,150,78)||hit(x,y,595,360,150,78)||hit(x,y,815,360,120,78)){miniScore++;earn(2,1);}}
        else if(screen.equals("ARCADE")){
            if(over){if(hit(x,y,300,285,170,65))startArcade(arcadeType);else if(hit(x,y,490,285,170,65))back();return;}
            if(arcadeType.equals("PUZZLE")&&x>=285&&x<=673&&y>=140&&y<=468){
                int col=(int)((x-285)/100),row=(int)((y-140)/82),idx=row*4+col;if(idx>=0&&idx<16&&puzzleTiles[idx]>=0){
                    if(selectedTile<0)selectedTile=idx;else if(selectedTile==idx)selectedTile=-1;else if(puzzleTiles[selectedTile]==puzzleTiles[idx]){
                        puzzleTiles[selectedTile]=-1;puzzleTiles[idx]=-1;selectedTile=-1;arcadeScore+=20;earn(8,3);boolean done=true;for(int v:puzzleTiles)if(v>=0)done=false;if(done){over=true;earn(120,30);}
                    }else selectedTile=idx;
                }
            }else if(arcadeType.equals("RUNNER")){
                if(hit(x,y,300,475,100,45))raceLane=Math.max(0,raceLane-1);else if(hit(x,y,560,475,100,45))raceLane=Math.min(2,raceLane+1);
            }else if(arcadeType.equals("RHYTHM")){
                if(hit(x,y,360,430,240,58)){if(noteY>=315&&noteY<=415){arcadeScore+=10;earn(5,2);noteY=-35;}else{misses++;if(misses>=4)over=true;}}
            }else if(arcadeType.equals("PET")){
                if(hit(x,y,210,465,150,48)){petHunger=Math.max(0,petHunger-35);petHappy=Math.min(100,petHappy+5);coins=Math.max(0,coins-2);}
                else if(hit(x,y,405,465,150,48)){petHappy=Math.min(100,petHappy+22);petHunger=Math.min(100,petHunger+5);}
                else if(hit(x,y,600,465,150,48)){petClean=Math.min(100,petClean+30);}
                if(petHunger<45&&petHappy>75&&petClean>75){arcadeScore++;earn(20,5);}
            }else if(arcadeType.equals("SPORT")){
                int lane=hit(x,y,220,455,150,48)?0:hit(x,y,405,455,150,48)?1:hit(x,y,590,455,150,48)?2:-1;
                if(lane>=0){if(lane!=keeperLane){arcadeScore++;earn(25,5);}arcadeRound++;keeperLane=rng.nextInt(3);if(arcadeRound>=5){over=true;if(arcadeScore>=3)earn(120,25);}}
            }else if(arcadeType.equals("FARM")){
                if(x>=270&&x<680&&y>=165&&y<400){int col=(int)((x-270)/145),row=(int)((y-165)/135),idx=row*3+col;if(idx>=0&&idx<6){if(farmCrop[idx]==0){farmCrop[idx]=1;}else if(farmCrop[idx]>=8){farmCrop[idx]=0;arcadeScore++;earn(35,6);}}}
            }else if(arcadeType.equals("STRATEGY")){
                if(y>=150&&y<455&&x>=640&&x<=780){if(coins>=20){coins-=20;arcadeRound++;arcadeScore=Math.min(100,arcadeScore+12);persist();if(arcadeScore>=100){over=true;earn(150,40);}}}
            }else if(arcadeType.equals("TAG")){
                if(y>=475&&y<=520){
                    if(hit(x,y,230,475,100,42))heroX=Math.max(180,heroX-45);
                    else if(hit(x,y,340,475,100,42))heroY=Math.max(160,heroY-45);
                    else if(hit(x,y,450,475,100,42))heroY=Math.min(440,heroY+45);
                    else if(hit(x,y,560,475,100,42))heroX=Math.min(780,heroX+45);
                }else if(y>=140&&y<=460&&x>=160&&x<=800){
                    heroX=Math.max(180,Math.min(780,x));heroY=Math.max(160,Math.min(440,y));
                }
                for(int i=0;i<5;i++)if(!tagFound[i]){float sx=240+(i*107)%510,sy=190+(i*61)%205;if(Math.hypot(heroX-sx,heroY-sy)<35){tagFound[i]=true;arcadeScore++;}}
                if(arcadeScore>=5){over=true;earn(150,35);}
            }else if(arcadeType.equals("TYCOON")){
                if(hit(x,y,300,455,150,48)){coins+=10;arcadeScore++;persist();}
                else if(hit(x,y,510,455,170,48)){if(coins>=50){coins-=50;earn(15,4);}}
            }
        }
        else if(screen.equals("SHOP")){if(hit(x,y,640,166,170,46)){int cost=rod*250;if(coins>=cost){coins-=cost;rod++;persist();}else notice="Không đủ xu";}else if(hit(x,y,640,261,170,46)){if(coins>=150){coins-=150;energy=Math.min(100,energy+25);persist();}}else if(hit(x,y,640,356,170,46)){if(coins>=300){coins-=300;gems+=5;persist();}}}
        else if(screen.equals("BAG")){if(hit(x,y,385,395,190,45)){character=(character+1)%3;persist();}}
        else if(screen.equals("TASK")){if(hit(x,y,685,165,120,48)&&dayFish>0){dayFish=0;earn(100,10);}}
        else if(screen.equals("SETTINGS")){if(hit(x,y,350,315,260,46))back();}
        if(xp>=level*100){xp-=level*100;level++;gems+=2;}persist();invalidate();}
    private void addCode(String s){if(code.size()<8)code.add(s);else notice="Tối đa 8 khối trong bản này";}
    private void back(){if("BUILD".equals(screen))screen=buildReturn;else screen="WORLD";over=false;paused=false;studioRun=false;reeling=false;persist();invalidate();}

    public boolean backToHub(){
        if ("WORLD".equals(screen)) return false;
        back();
        return true;
    }
}
