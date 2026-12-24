// SPDX-License-Identifier: GPL-3.0
// From the repository root: java tools/PrepareDriveTuneIcon.java [original-2048px.jpeg]
// Without an argument this regenerates Android assets from the cropped, metadata-free PNG.
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

class PrepareDriveTuneIcon {
    static final String RES = "app/src/main/res/";
    static final int SIDE = 1252;
    static final int LAYER = 432; // 108 dp; most launchers display the middle 72 dp.
    static double smooth(double a, double b, double value) {
        double t = min(1, max(0, (value-a)/(b-a)));
        return t*t*(3-2*t);
    }
    static int color(int argb, int channel) { return (argb >>> (channel*8)) & 255; }
    static int greenGap(int rgb) { return color(rgb,1)-color(rgb,2); }
    static BufferedImage canvas(int n) { return new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB); }
    static void save(BufferedImage image, String path) throws IOException {
        File file = new File(path);
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
    }
    static BufferedImage resize(BufferedImage input, int size) {
        while (input.getWidth() != size) {
            int width = max(size, input.getWidth()/2);
            BufferedImage out = canvas(width);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setComposite(AlphaComposite.Src);
            g.drawImage(input, 0, 0, width, width, null);
            g.dispose();
            input = out;
        }
        return input;
    }
    static BufferedImage crop(File jpeg) throws IOException {
        BufferedImage original = ImageIO.read(jpeg);
        if (original.getWidth()!=2048 || original.getHeight()!=2048)
            throw new IllegalArgumentException("Expected the original 2048 x 2048 artwork");
        BufferedImage tile = canvas(SIDE);
        // Trace just the first solid green edge on each ray. A smoothed, single closed
        // contour excludes the white canvas, JPEG noise, and external grey/green shadows.
        int rays = 4096;
        double[] edge = new double[rays], clean = new double[rays];
        for(int i=0;i<rays;i++){
            double theta = 2*PI*i/rays;
            double dx=cos(theta), dy=sin(theta);
            for(int r=870;r>=588;r--) {
                int c=original.getRGB((int)(1024+r*dx),(int)(1024+r*dy));
                if(greenGap(c)>50 && color(c,1)-color(c,0)>28) { edge[i]=r;break; }
            }
            if(edge[i]==0) throw new IOException("No solid green edge detected");
        }
        for(int i=0;i<rays;i++){
            double sum=0;
            for(int j=-22;j<=22;j++) sum+=edge[(i+j+rays)%rays]*(23-abs(j));
            clean[i]=sum/529.-3.0; // trim the original white JPEG fringe
        }
        for (int y=0;y<SIDE;y++) for (int x=0;x<SIDE;x++) {
            double dx=x+.5-SIDE/2.,dy=y+.5-SIDE/2.;
            double index=(atan2(dy,dx)/(2*PI)+1)*rays;
            int i=(int)index;
            double r=clean[i%rays]*(1-(index-i))+clean[(i+1)%rays]*(index-i);
            int a=(int)round(255*smooth(-.65,.65,r-hypot(dx,dy)));
            if(a>0) tile.setRGB(x,y,(original.getRGB(398+x,398+y)&0xffffff)|(a<<24));
        }
        return tile;
    }
    static BufferedImage circle(BufferedImage src) {
        int n = src.getWidth();
        BufferedImage result = canvas(n);
        for (int y=0;y<n;y++) for (int x=0;x<n;x++) {
            int a = (int)round(255*smooth(-.6,.6,n*.5-hypot(x+.5-n*.5,y+.5-n*.5)));
            if (a>0) result.setRGB(x,y,(src.getRGB(x,y)&0xffffff)|(a<<24));
        }
        return result;
    }
    // Smooth green plate sampled from the four unobstructed corners of the supplied tile.
    static int plate(BufferedImage tile, double u, double v) {
        int rgb=0xff000000;
        double x = min(1,max(0,(u-.11)/.78)), y=min(1,max(0,(v-.11)/.78));
        for(int c=0;c<3;c++){
            double a = color(tile.getRGB(138,138),c)*(1-x)+color(tile.getRGB(SIDE-139,138),c)*x;
            double b = color(tile.getRGB(138,SIDE-139),c)*(1-x)+color(tile.getRGB(SIDE-139,SIDE-139),c)*x;
            rgb |= ((int)round(a*(1-y)+b*y)) << (8*c);
        }
        return rgb;
    }
    static BufferedImage[] layers(BufferedImage tile) {
        BufferedImage bg=canvas(LAYER), fg=canvas(LAYER), mono=canvas(LAYER);
        BufferedImage face=resize(tile,294);
        // Separate the light relief at full resolution, before resampling its edge.
        // The green shadow is visible only in the colour layer, never in themed icons.
        BufferedImage relief=canvas(SIDE);
        for (int y=0;y<SIDE;y++) for(int x=0;x<SIDE;x++) {
            if(hypot(x+.5-SIDE/2.,y+.5-SIDE/2.)>SIDE*.385) continue;
            int c=tile.getRGB(x,y);
            int a=(int)round(255*smooth(162,205,min(color(c,2),color(c,0))));
            if(a>0) relief.setRGB(x,y,(a<<24)|0xffffff);
        }
        BufferedImage mark=resize(relief,face.getWidth());
        int pad=(LAYER-face.getWidth())/2;
        int[] distance = new int[LAYER*LAYER];
        java.util.Arrays.fill(distance, LAYER);
        for(int y=0;y<LAYER;y++) for (int x=0;x<LAYER;x++) {
            double u=(x+.5-pad)/face.getWidth(),v=(y+.5-pad)/face.getHeight();
            bg.setRGB(x,y,plate(tile,u,v));
            if (hypot(u-.5,v-.5)>.385) continue;
            int a=mark.getRGB(x-pad,y-pad)>>>24;
            if(a!=0) mono.setRGB(x,y,(a<<24)|0xffffff);
        }
        // Remove isolated JPEG pinholes / specks before deriving either adaptive layer.
        boolean[] seen=new boolean[distance.length];
        int[] queue=new int[distance.length];
        int pieces=0;
        for(int i=0;i<distance.length;i++) {
            if(seen[i] || (mono.getRGB(i%LAYER,i/LAYER)>>>24)==0) continue;
            int start=0,end=1;
            queue[0]=i;
            seen[i]=true;
            while(start<end) {
                int p=queue[start++];
                for(int dx=-1;dx<=1;dx++) for(int dy=-1;dy<=1;dy++) {
                    int q=p+dy*LAYER+dx;
                    if(seen[q] || (mono.getRGB(q%LAYER,q/LAYER)>>>24)==0) continue;
                    queue[end++]=q;
                    seen[q]=true;
                }
            }
            if(end>=100) pieces++;
            for(int k=0;k<end;k++) {
                int p=queue[k];
                if(end<100) mono.setRGB(p%LAYER,p/LAYER,0);
                else if((mono.getRGB(p%LAYER,p/LAYER)>>>24)>128) distance[p]=0;
            }
        }
        if(pieces!=3) throw new IllegalStateException("Expected a note and two arcs");
        // The shaded area belongs to the raised glyph, not to the rectangular source.
        // Recover only its darkening relative to the green plate, leaving no green halo.
        for(int i=0;i<distance.length;i++) {
            if(i%LAYER!=0) distance[i]=min(distance[i],1+distance[i-1]);
            if(i>=LAYER) distance[i]=min(distance[i],1+distance[i-LAYER]);
        }
        for(int i=distance.length-1;i>=0;i--) {
            if(i%LAYER!=LAYER-1) distance[i]=min(distance[i],1+distance[i+1]);
            if(i<distance.length-LAYER) distance[i]=min(distance[i],1+distance[i+LAYER]);
            if(distance[i]>=28) continue;
            int x=i%LAYER, y=i/LAYER;
            int c=face.getRGB(x-pad,y-pad);
            int a=mono.getRGB(x,y)>>>24;
            int surface=color(bg.getRGB(x,y),1);
            int shadow=(int)round(255*max(0,surface-color(c,1)-5.0)/surface *
                    (1-smooth(6,26,distance[i])));
            if (a==0 && shadow==0) continue;
            // Remove green contamination in semi-transparent note pixels. In the
            // interior retain the original white/ivory tint and raised surface.
            int combined=a+shadow*(255-a)/255;
            int rgb=0;
            for(int k=0;k<3;k++){
                double ink=color(c,k);
                if(a<255) ink=ink*(a/255.)+(1-a/255.)*245;
                rgb|=((int)round(ink*a/combined))<<(8*k);
            }
            fg.setRGB(x,y,(combined<<24)|rgb);
        }
        return new BufferedImage[]{bg,fg,mono};
    }
    public static void main(String[] args) throws IOException {
        String master="assets/drivetune.png";
        BufferedImage tile = args.length==1 ? crop(new File(args[0])) : ImageIO.read(new File(master));
        if (tile.getWidth()!=SIDE || tile.getHeight()!=SIDE) throw new IOException("Wrong master size");
        if (args.length==1) save(tile,master);
        // A separate round crop stays inside the bevel; otherwise its four tangencies
        // look like isolated white marks on a dark launcher.
        BufferedImage round=circle(tile.getSubimage(42,42,SIDE-84,SIDE-84));
        save(resize(tile,512),"fastlane/metadata/android/en-US/images/icon.png");
        String[] densities={"mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"};
        int[] sizes={48,72,96,144,192};
        for(int i=0;i<sizes.length;i++) {
            String base=RES+"mipmap-"+densities[i]+"/ic_launcher";
            save(resize(tile,sizes[i]),base+".png");
            save(resize(round,sizes[i]),base+"_round.png");
        }
        BufferedImage[] assets=layers(tile);
        String[] names={"ic_launcher_background","launcher_foreground","launcher_monochrome"};
        for(int i=0;i<names.length;i++) save(assets[i],RES+"drawable-nodpi/"+names[i]+".png");
    }
}
