import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;

/** Decode separately fetched game PNGs using the JDK, without a test-only PNG dependency. */
public final class WindowSkinFixtures {
  public static void main(String[] args)throws Exception {
    for(String edition:new String[]{"kanto","hoenn"}) {
      Path output=Paths.get(args[1],edition);Files.createDirectories(output);
      for(String name:new String[]{"001-Blue01.png","speech hgss 1.png","speech frlg.png","default_opaque.png"}) {
        BufferedImage image=ImageIO.read(Paths.get(args[0],edition,"Windowskins",name).toFile());
        if(image==null)throw new IOException("Invalid pinned skin: "+name);
        try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(output.resolve(name+".rgba")))) {
          out.writeInt(image.getWidth());out.writeInt(image.getHeight());
          for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)out.writeInt(image.getRGB(x,y));
        }
      }
    }
  }
}
