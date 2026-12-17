package com.blockworld.game;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.*;
import java.util.Random;
import org.json.JSONArray;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class GameRenderer implements GLSurfaceView.Renderer {
    static final int N=48,H=18;
    final int[][][] world=new int[N][H][N];
    final Context ctx;
    final float[] proj=new float[16],view=new float[16],model=new float[16],mvp=new float[16];
    int program,pos,col,mat;
    float yaw=0f,pitch=-.18f;
    float px=N/2f,py=8,pz=N/2f,moveX,moveY,vertical=0;
    boolean creative=true,sprinting=false,sneaking=false,onGround=false;
    int selectedBlock=1;
    final FloatBuffer vertices;
    static final float[] C={
      -.5f,-.5f,-.5f, .5f,-.5f,-.5f, .5f,.5f,-.5f, -.5f,.5f,-.5f,
      -.5f,-.5f,.5f, .5f,-.5f,.5f, .5f,.5f,.5f, -.5f,.5f,.5f};
    static final short[] I={0,1,2,0,2,3,4,6,5,4,7,6,0,4,5,0,5,1,3,2,6,3,6,7,1,5,6,1,6,2,0,3,7,0,7,4};

    public GameRenderer(Context c){
      ctx=c;float[] a=new float[I.length*3];
      for(int k=0;k<I.length;k++){int p=I[k]*3;a[k*3]=C[p];a[k*3+1]=C[p+1];a[k*3+2]=C[p+2];}
      vertices=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();vertices.put(a).position(0);terrain();
      py=ground(px,pz)+1.65f;
    }
    int ground(float x,float z){int ix=Math.max(0,Math.min(N-1,(int)x)),iz=Math.max(0,Math.min(N-1,(int)z));for(int y=H-1;y>=0;y--)if(world[ix][y][iz]!=0)return y+1;return 1;}
    void terrain(){
      Random r=new Random(7185);
      for(int x=0;x<N;x++)for(int z=0;z<N;z++){
        int h=Math.max(2,Math.min(8,4+(int)(Math.sin(x*.24)*1.7+Math.cos(z*.21)*1.6)+r.nextInt(2)));
        for(int y=0;y<h;y++)world[x][y][z]=y==h-1?1:y>h-4?2:3;
        if(r.nextFloat()<.025&&x>2&&z>2&&x<N-3&&z<N-3){
          for(int y=h;y<h+4&&y<H;y++)world[x][y][z]=4;
          for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=2;dy<=5;dy++)
            if(Math.abs(dx)+Math.abs(dz)+(dy==5?1:0)<5&&h+dy<H)world[x+dx][h+dy][z+dz]=5;
        }
      }
    }
    int shader(int type,String source){int id=GLES20.glCreateShader(type);GLES20.glShaderSource(id,source);GLES20.glCompileShader(id);return id;}
    public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 g,javax.microedition.khronos.egl.EGLConfig c){
      int v=shader(35633,"attribute vec4 a;uniform mat4 m;void main(){gl_Position=m*a;}");
      int f=shader(35632,"precision mediump float;uniform vec4 c;void main(){gl_FragColor=c;}");
      program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
      pos=GLES20.glGetAttribLocation(program,"a");col=GLES20.glGetUniformLocation(program,"c");mat=GLES20.glGetUniformLocation(program,"m");
      GLES20.glEnable(GLES20.GL_DEPTH_TEST);GLES20.glClearColor(.48f,.72f,.91f,1);
    }
    public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 g,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(proj,0,72,(float)w/Math.max(1,h),.1f,110);}
    public void onDrawFrame(javax.microedition.khronos.opengles.GL10 g){
      updatePlayer();
      GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
      float dx=(float)(Math.sin(yaw)*Math.cos(pitch)),dy=(float)Math.sin(pitch),dz=(float)(-Math.cos(yaw)*Math.cos(pitch));
      Matrix.setLookAtM(view,0,px,py,pz,px+dx,py+dy,pz+dz,0,1,0);
      GLES20.glUseProgram(program);vertices.position(0);GLES20.glEnableVertexAttribArray(pos);GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,0,vertices);
      for(int x=0;x<N;x++)for(int y=0;y<H;y++)for(int z=0;z<N;z++){
        int t=world[x][y][z];if(t==0)continue;
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.multiplyMM(mvp,0,view,0,model,0);Matrix.multiplyMM(mvp,0,proj,0,mvp,0);
        GLES20.glUniformMatrix4fv(mat,1,false,mvp,0);
        float r=.48f,gr=.32f,b=.18f;
        if(t==1){r=.28f;gr=.72f;b=.25f;}else if(t==2){r=.48f;gr=.30f;b=.15f;}else if(t==3){r=.43f;gr=.45f;b=.48f;}else if(t==4){r=.38f;gr=.23f;b=.11f;}else if(t==5){r=.12f;gr=.48f;b=.17f;}
        // Draw each cube face with directional light for visible depth.
        float[] shade={.72f,.82f,.88f,1f,.93f,.62f};
        for(int face=0;face<6;face++){
          int nx=x,ny=y,nz=z;
          if(face==0)nz--; if(face==1)nz++; if(face==2)ny--; if(face==3)ny++; if(face==4)nx++; if(face==5)nx--;
          if(nx>=0&&nx<N&&ny>=0&&ny<H&&nz>=0&&nz<N&&world[nx][ny][nz]!=0)continue;
          float s=shade[face];GLES20.glUniform4f(col,r*s,gr*s,b*s,1);
          GLES20.glDrawArrays(GLES20.GL_TRIANGLES,face*6,6);
        }
      }
      GLES20.glDisableVertexAttribArray(pos);
    }
    void updatePlayer(){
      float speed=sneaking?1.25f:(sprinting?5.4f:3.25f);
      float forward=-moveY*speed/60f,side=moveX*speed/60f;
      float nx=px+(float)Math.sin(yaw)*forward+(float)Math.cos(yaw)*side;
      float nz=pz-(float)Math.cos(yaw)*forward+(float)Math.sin(yaw)*side;
      nx=Math.max(1.2f,Math.min(N-1.2f,nx));nz=Math.max(1.2f,Math.min(N-1.2f,nz));
      if(py<ground(nx,nz)+2.1f){px=nx;pz=nz;}
      if(!creative){vertical-=.018f;py+=vertical;if(py<=ground(px,pz)+1.65f){py=ground(px,pz)+1.65f;vertical=0;onGround=true;}else onGround=false;}
      else py=ground(px,pz)+1.65f;
    }
    public void setMove(float x,float y){moveX=Math.max(-1,Math.min(1,x));moveY=Math.max(-1,Math.min(1,y));}
    public void jump(){if(creative){py+=1.2f;}else if(onGround){vertical=.24f;onGround=false;}}
    public void look(float x,float y){yaw-=x;pitch=Math.max(-1.25f,Math.min(.9f,pitch+y));}
    public void edit(boolean place){
      float dx=(float)Math.sin(yaw),dz=(float)-Math.cos(yaw);
      int x=Math.max(0,Math.min(N-1,Math.round(px+dx*3)));
      int z=Math.max(0,Math.min(N-1,Math.round(pz+dz*3)));
      int y=Math.max(0,Math.min(H-1,Math.round(py-1.2f)));
      if(place){if(world[x][y][z]==0)world[x][y][z]=selectedBlock;}
      else {for(int yy=Math.min(H-1,y+1);yy>=Math.max(0,y-2);yy--)if(world[x][yy][z]!=0){world[x][yy][z]=0;break;}}
    }
    public void save(Context c){try{JSONArray a=new JSONArray();for(int x=0;x<N;x++)for(int y=0;y<H;y++)for(int z=0;z<N;z++)if(world[x][y][z]!=0)a.put(x+","+y+","+z+","+world[x][y][z]);try(FileOutputStream o=c.openFileOutput("world.json",0)){o.write(a.toString().getBytes(StandardCharsets.UTF_8));}}catch(Exception ignored){}}
    public void load(Context c){try{byte[] b;try(FileInputStream in=c.openFileInput("world.json")){b=new byte[in.available()];in.read(b);}JSONArray a=new JSONArray(new String(b,StandardCharsets.UTF_8));for(int x=0;x<N;x++)for(int y=0;y<H;y++)for(int z=0;z<N;z++)world[x][y][z]=0;for(int i=0;i<a.length();i++){String[] p=a.getString(i).split(",");world[Integer.parseInt(p[0])][Integer.parseInt(p[1])][Integer.parseInt(p[2])]=Integer.parseInt(p[3]);}}catch(Exception ignored){}}
}
