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
 static final int N=24,H=12; final int[][][] world=new int[N][H][N]; final Context ctx;
 final float[] proj=new float[16],view=new float[16],model=new float[16],mvp=new float[16];
 int program,pos,col,mat; float yaw=.65f,pitch=-.28f; boolean creative=true;
 final FloatBuffer vertices;
 static final float[] C={-.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,.5f};
 static final short[] I={0,1,2,0,2,3,4,6,5,4,7,6,0,4,5,0,5,1,3,2,6,3,6,7,1,5,6,1,6,2,0,3,7,0,7,4};
 public GameRenderer(Context c){ctx=c;float[] a=new float[I.length*3];for(int k=0;k<I.length;k++){int p=I[k]*3;a[k*3]=C[p];a[k*3+1]=C[p+1];a[k*3+2]=C[p+2];}
 vertices=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();vertices.put(a).position(0);terrain();}
 void terrain(){Random r=new Random(7185);for(int x=0;x<N;x++)for(int z=0;z<N;z++){int h=Math.max(2,Math.min(7,4+(int)(Math.sin(x*.4)*1.5+Math.cos(z*.31)*1.4)+r.nextInt(2)));for(int y=0;y<h;y++)world[x][y][z]=y==h-1?1:y>h-4?2:3;
 if(r.nextFloat()<.035&&x>1&&z>1&&x<N-2&&z<N-2){for(int y=h;y<h+3&&y<H;y++)world[x][y][z]=4;for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int dy=2;dy<=4;dy++)if(Math.abs(dx)+Math.abs(dz)+(dy==4?1:0)<4&&h+dy<H)world[x+dx][h+dy][z+dz]=5;}}}
 int shader(int t,String s){int id=GLES20.glCreateShader(t);GLES20.glShaderSource(id,s);GLES20.glCompileShader(id);return id;}
 public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 g,javax.microedition.khronos.egl.EGLConfig c){int v=shader(35633,"attribute vec4 a;uniform mat4 m;void main(){gl_Position=m*a;}"),f=shader(35632,"precision mediump float;uniform vec4 c;void main(){gl_FragColor=c;}");program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);pos=GLES20.glGetAttribLocation(program,"a");col=GLES20.glGetUniformLocation(program,"c");mat=GLES20.glGetUniformLocation(program,"m");GLES20.glEnable(2929);GLES20.glClearColor(.48f,.72f,.91f,1);}
 public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 g,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(proj,0,68,(float)w/Math.max(1,h),.1f,100);}
 public void onDrawFrame(javax.microedition.khronos.opengles.GL10 g){GLES20.glClear(16640);float x=N/2f,y=8,z=N/2f,dx=(float)(Math.sin(yaw)*Math.cos(pitch)),dy=(float)Math.sin(pitch),dz=(float)(-Math.cos(yaw)*Math.cos(pitch));Matrix.setLookAtM(view,0,x,y,z,x+dx,y+dy,z+dz,0,1,0);GLES20.glUseProgram(program);vertices.position(0);GLES20.glEnableVertexAttribArray(pos);GLES20.glVertexAttribPointer(pos,3,5126,false,0,vertices);
 for(int i=0;i<N;i++)for(int j=0;j<H;j++)for(int k=0;k<N;k++){int t=world[i][j][k];if(t==0)continue;Matrix.setIdentityM(model,0);Matrix.translateM(model,0,i,j,k);Matrix.multiplyMM(mvp,0,view,0,model,0);Matrix.multiplyMM(mvp,0,proj,0,mvp,0);GLES20.glUniformMatrix4fv(mat,1,false,mvp,0);float r=.48f,gr=.32f,b=.18f;if(t==1){r=.25f;gr=.67f;b=.23f;}if(t==2){r=.4f;gr=.27f;b=.14f;}if(t==3){r=.48f;gr=.49f;b=.51f;}if(t==4){r=.36f;gr=.22f;b=.1f;}if(t==5){r=.13f;gr=.46f;b=.17f;}GLES20.glUniform4f(col,r,gr,b,1);GLES20.glDrawArrays(4,0,I.length);}GLES20.glDisableVertexAttribArray(pos);}
 public void look(float x,float y){yaw-=x;pitch=Math.max(-1.1f,Math.min(.5f,pitch+y));}
 public void edit(boolean place){int x=Math.max(0,Math.min(N-1,Math.round(N/2f+(float)Math.sin(yaw)*3))),z=Math.max(0,Math.min(N-1,Math.round(N/2f-(float)Math.cos(yaw)*3)));if(place){int y=5;if(world[x][y][z]==0)world[x][y][z]=1;}else for(int y=H-1;y>=0;y--)if(world[x][y][z]!=0){world[x][y][z]=0;break;}}
 public void save(Context c){try{JSONArray a=new JSONArray();for(int x=0;x<N;x++)for(int y=0;y<H;y++)for(int z=0;z<N;z++)if(world[x][y][z]!=0)a.put(x+","+y+","+z+","+world[x][y][z]);try(FileOutputStream o=c.openFileOutput("world.json",0)){o.write(a.toString().getBytes(StandardCharsets.UTF_8));}}catch(Exception ignored){}}
 public void load(Context c){try{byte[] b;try(FileInputStream in=c.openFileInput("world.json")){b=new byte[in.available()];in.read(b);}JSONArray a=new JSONArray(new String(b,StandardCharsets.UTF_8));for(int x=0;x<N;x++)for(int y=0;y<H;y++)for(int z=0;z<N;z++)world[x][y][z]=0;for(int i=0;i<a.length();i++){String[] p=a.getString(i).split(",");world[Integer.parseInt(p[0])][Integer.parseInt(p[1])][Integer.parseInt(p[2])]=Integer.parseInt(p[3]);}}catch(Exception ignored){}}
}
