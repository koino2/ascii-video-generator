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
        int reduction = 50;
        try {
            img = ImageConverter.resizeImageFont(ImageIO.read(path));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (img != null){
            int newX = img.getWidth() / reduction;
            int newY = img.getHeight() / reduction;

            text = ImageConverter.convertImageToRawAsciiMod(img, newX, newY);
            System.out.println(text);
        }
    }
}
