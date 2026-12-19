import asciilib.ImageConverter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Loading image...");
        String text;
        File path = new File("assets/test/testImage.jpg");
        BufferedImage img;
        int reduction = 50;
        try {
            img = ImageIO.read(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (img != null){
            System.out.println("Loaded image");
            int newX = img.getWidth() / reduction;
            int newY = img.getHeight() / reduction;

            text = ImageConverter.convertImageToRawASCIIHalfPixel(ImageConverter.resizeImage(img, (float)1/50));
            System.out.println(text);
        }
    }
}
