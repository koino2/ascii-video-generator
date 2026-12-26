import asciilib.ImageConverter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class Main {
    public static String helptext;
    public static void main(String[] args) throws IOException {
        if (args.length != 3) System.out.println(helptext);
        String path = args[0];
        String algorithm = args[1];
        String scaleStr = args[2];

        float scale = Float.parseFloat(scaleStr);

        System.out.println("Loading image...");

        File file = new File(path);
        BufferedImage img;
        int reduction = 50;
        try {
            img = ImageIO.read(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String text = "Failed to generate text";
        if (img != null){
            System.out.println("Loaded image");
            if (Objects.equals(algorithm, "halfpixel")){
                text = ImageConverter.convertImageToRawASCIIHalfPixel(
                        ImageConverter.resizeImage(
                                img,
                                (float)1/scale,
                                (float)1/scale*2
                        )
                );
            } else if(Objects.equals(algorithm, "characters")){
                text = ImageConverter.convertImageToRawAsciiMod(
                        img, (int) (img.getWidth() / scale), (int) (img.getHeight() / (scale*2))
                );
            } else {
                System.out.println(helptext);
            }

            System.out.println(text);

        }
    }
}
