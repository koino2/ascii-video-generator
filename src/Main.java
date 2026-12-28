import asciilib.ImageConverter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

public class Main {
    public static String helptext = """
            ASCII IMAGE CONVERTER HELP TEXT
            
            The program requires these 3 arguments:
            1) File path: The path of the image to be converted into terminal art
               Write the path within double quotes. For example: "assets/test/testImage.jpg"
            
            2) Algorithm Type: The name of the algorithm to be used in conversion.
               This program can convert images into terminal art by two methods: 
                  a) Half-Pixel rendering: Upper half characters (▀) are used to represent 2 pixels in a terminal character.
                     This method is much faster and looks okay for photographs and pixel art
                     To use this, put the second argument as "halfpixel"
                  b) Characters rendering: This method is much more complicated but can sometimes result in better looking results.
                     It uses various foreground characters with corresponding background and foreground colours, compares each generated character render with the corresponding subimage in the real target image and picks the best result.
                     Because it uses so many pixel comparisons on thousands or more iterations of entire images, this method takes a LOT longer to render than the other method.
                     To use this, put the second argument as "characters"
                     
            3) Scale Reduction: How many times smaller the generated image (in characters) is compared to the original image (in pixels).
               I suck at explaining things
               Since each character in the terminal is roughly twice as high as how wide it is, the Y-axis scale reduction is DOUBLED.
               For example, a 100x100 image, with this argument as "10" would result in a terminal image of dimentions 10x5. (100 / 10, 100 / (10*2))
               Keep this at a kind of high value so that the image is small enough to see in the terminal properly and it takes a reasonable time to render
               
            All together, the final command would be something like: "path to your file" halfpixel 50, for half-pixel rendering at scale 50
            
            Failed to generate text
            """;
    public static void main(String[] args) throws IOException {
        for (int i = 0; i < args.length; i++) {
            System.out.println("Argument 1: "+args[i]);
        }

        if (args.length >= 1 && Objects.equals(args[0], "validc")){
            System.out.println(Arrays.toString(ImageConverter.validCharacters));
            System.exit(0);
        }

        if (args.length < 1 || Objects.equals(args[0], "help") || args.length != 3) {
            System.out.println(helptext);
            System.exit(new Random().nextInt()); // jobless :D
        }
        String path = args[0];
        String algorithm = args[1];
        String scaleStr = args[2];

        float scale = 0;
        try {
            scale = Float.parseFloat(scaleStr);
        } catch(Exception e){
            System.out.println(helptext);
            System.exit(1);
        }

        System.out.print("Loading image...");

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
            System.out.print("\rLoaded image");
            if (Objects.equals(algorithm, "halfpixel")){
                text = ImageConverter.convertImageToRawASCIIHalfPixel(
                        ImageConverter.resizeImage(
                                img,
                                (float)1/scale,
                                (float)1/(scale*2)
                        )
                );
            } else if(Objects.equals(algorithm, "characters")){
                text = ImageConverter.convertImageToRawAsciiMod(
                        img, (int) (img.getWidth() / scale), (int) (img.getHeight() / (scale*2))
                );
            } else {
                System.out.println(helptext);
            }
            System.out.println();
            System.out.println(text);

        }
    }
}
