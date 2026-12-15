import asciilib.ImageConverter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        String text;
        File path = new File("assets/test/testImage.jpg");
        BufferedImage img;
        int reduction = 1000;
        try {
            img = ImageIO.read(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (img != null){
            int newX = img.getWidth() / reduction;
            int newY = img.getHeight() / reduction;
            text = ImageConverter.convertImageToRawAsciiMod(ImageConverter.resizeImageFont(img), newX, newY);
            ImageIO.write(ImageConverter.resizeImageFont(img), "png", new File("assets/test/output.png"));
            System.out.println(text);
        }
    }
}
