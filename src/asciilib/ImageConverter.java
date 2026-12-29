package asciilib;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ImageConverter {

    public static char[] validCharacters = getValidCharacters(new File("assets/validCharacters.txt"));

    public static BufferedImage tempImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    public static Graphics tempGraphics = tempImage.createGraphics();

    public static Font font = new Font("Jetbrains Mono", Font.PLAIN, 13);

    public static String convertImageToRawAsciiMod(BufferedImage image, int xSize, int ySize){
        String[][] output = new String[ySize][xSize];

        // o(frames * xsize * ysize * characters * charX * charY * charX * charY)
        for (int y = 0; y < output.length; y++) {
            for (int x = 0; x < output[y].length; x++) {
                float xPercent = (float) x / output[y].length;
                float yPercent = (float) y / output.length;
                float x2Percent = (float) (x + 1) / output[y].length;
                float y2Percent = (float) (y + 1) / output.length;
                BufferedImage rawSubImage = image.getSubimage(
                        (int) (xPercent * image.getWidth()), (int) (yPercent * image.getHeight()),
                        (int) (x2Percent * image.getWidth()-xPercent * image.getWidth()), (int) (y2Percent * image.getHeight()-yPercent * image.getHeight())
                );

                BufferedImage subImage = new BufferedImage(rawSubImage.getWidth(), rawSubImage.getHeight(), BufferedImage.TYPE_INT_ARGB);
                subImage.createGraphics().drawImage(rawSubImage, 0, 0, subImage.getWidth(), subImage.getHeight(), null);

                int[][] subImagePixels = new int[subImage.getHeight()][subImage.getWidth()];
                int[] subImageData = ((DataBufferInt) subImage.getRaster().getDataBuffer()).getData();
                for (int copyY = 0; copyY < subImage.getHeight(); copyY++) {
                    for (int copyX = 0; copyX < subImage.getWidth(); copyX++) {
                        subImagePixels[copyY][copyX] = subImageData[copyY*subImage.getWidth() + copyX];
                    }
                }

                char bestCharacter = ' ';
                float bestSimilarity = -1;
                Color bestBG = new Color(0, 0, 0);
                Color bestFG = new Color(0, 0, 0);

                for (char character : validCharacters){
                    FontMetrics fm = tempGraphics.getFontMetrics(font);
                    int width = fm.stringWidth(String.valueOf(character));
                    int height = fm.getHeight();

                    BufferedImage characterImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                    Graphics characterGraphics = characterImage.createGraphics();

                    characterGraphics.drawString(String.valueOf(character), 0, characterImage.getHeight());

                    int[][] characterImagePixels = new int[characterImage.getHeight()][characterImage.getWidth()];
                    int[] characterImageData = ((DataBufferInt) characterImage.getRaster().getDataBuffer()).getData();
                    for (int copyY = 0; copyY < characterImage.getHeight(); copyY++) {
                        for (int copyX = 0; copyX < characterImage.getWidth(); copyX++) {
                            characterImagePixels[copyY][copyX] = characterImageData[copyY*characterImage.getWidth() + copyX];
                        }
                    }

                    int baseRGB = characterImagePixels[0][0];

                    List<Integer> bgColors = new ArrayList<>();
                    List<Integer> fgColors = new ArrayList<>();

                    for (int imgY = 0; imgY < characterImage.getHeight(); imgY++) {
                        for (int imgX = 0; imgX < characterImage.getWidth(); imgX++) {
                            if (characterImagePixels[imgY][imgX] != baseRGB){
                                fgColors.add(subImagePixels[imgY][imgX]);
                                //System.out.println("new fg colour's red:"+new Color(subImagePixels[imgY][imgX]).getRed());
                            }
                            else {
                                bgColors.add(subImagePixels[imgY][imgX]);
                            }
                        }
                    }
                    int bgRSum = 0;
                    int bgGSum = 0;
                    int bgBSum = 0;
                    int fgRSum = 0;
                    int fgGSum = 0;
                    int fgBSum = 0;
                    for (Integer bgColor : bgColors) {
                        bgRSum += (bgColor >> 16) & 0xff;
                        bgGSum += (bgColor >> 8) & 0xff;
                        bgBSum += bgColor & 0xff;
                    }
                    int bgR = Math.round((float) bgRSum / bgColors.size());
                    int bgG = Math.round((float) bgGSum / bgColors.size());
                    int bgB = Math.round((float) bgBSum / bgColors.size());
                    for (Integer fgColor : fgColors) {
                        fgRSum += (fgColor >> 16) & 0xff;
                        fgGSum += (fgColor >> 8) & 0xff;
                        fgBSum += fgColor & 0xff;
                    }
                    int fgR = Math.round((float) fgRSum / fgColors.size());
                    int fgG = Math.round((float) fgGSum / fgColors.size());
                    int fgB = Math.round((float) fgBSum / fgColors.size());
                    Color avgBG = new Color(bgR, bgG, bgB);
                    Color avgFG = new Color(fgR, fgG, fgB);

                    //System.out.println("fgrsum: "+fgRSum + " fgColours size: "+fgColors.size());
                    //System.out.println("bgrsum: "+bgRSum + " bgColours size: "+bgColors.size());

                    characterGraphics.setColor(avgBG);
                    characterGraphics.fillRect(0, 0, characterImage.getWidth(), characterImage.getHeight());
                    characterGraphics.setColor(avgFG);
                    characterGraphics.drawString(String.valueOf(character), 0, characterImage.getHeight());

                    float similarity = ImageComparison.compare(subImage, characterImage);

                    if (similarity > bestSimilarity){
                        bestCharacter = character;
                        bestSimilarity = similarity;
                        bestBG = avgBG;
                        bestFG = avgFG;
                    }
                }

                if (x == 0) System.out.printf("\rRendering %.2f percent done", yPercent*100);

                //System.out.println("BG: "+bestBG.getRGB()+", FG: "+bestBG.getRGB()+", Char: "+bestCharacter);
                //System.out.println(bestFG.getRed());
                //System.out.println(bestFG.getRed() + " " + bestFG.getGreen() + " " + bestFG.getBlue());
                output[y][x] = ColorLib.get24bitColorBackgroundString(bestBG) + ColorLib.get24bitColorForegroundString(bestFG) + bestCharacter;
            }
        }

        StringBuilder finalOutput = new StringBuilder();
        for (int y = 0; y < output.length; y++) {
            for (int x = 0; x < output[y].length; x++) {
                finalOutput.append(output[y][x]);
            }
            finalOutput.append(ColorLib.ansiReset);
            finalOutput.append("\n");
        }
        System.out.print("\r\u001B[2KRendering finished");
        System.out.flush();
        return finalOutput.toString();
    }

    public static String convertImageToRawASCIIHalfPixel(BufferedImage rawimage){
        BufferedImage image = new BufferedImage(rawimage.getWidth(), rawimage.getHeight(), BufferedImage.TYPE_INT_ARGB);
        image.createGraphics().drawImage(rawimage, 0, 0, image.getWidth(), image.getHeight(), null);

        int width = image.getWidth();
        int height = image.getHeight();

        int[] rawData = ((DataBufferInt)(image.getRaster().getDataBuffer())).getData();
        int[][] pixels = new int[height][width];
        for (int y = 0; y < pixels.length; y++) {
            for (int x = 0; x < pixels[y].length; x++) {
                pixels[y][x] = rawData[y*width+x];
            }
        }
        StringBuilder output = new StringBuilder();
        System.out.println("");
        for (int y = 0; y < pixels.length-1; y+=2) {
            for (int x = 0; x < pixels[y].length; x++) {
                int fr = (pixels[y][x] >> 16) & 0xff;
                int fg = (pixels[y][x] >> 8) & 0xff;
                int fb = pixels[y][x] & 0xff;
                int br = (pixels[y+1][x] >> 16) & 0xff;
                int bg = (pixels[y+1][x] >> 8) & 0xff;
                int bb = pixels[y+1][x] & 0xff;
                output.append(ColorLib.get24bitColorForegroundString(new Color(fr, fg, fb)));
                output.append(ColorLib.get24bitColorBackgroundString(new Color(br, bg, bb)));
                output.append("▀");
            }
            output.append(ColorLib.ansiReset);
            output.append("\n");
            float percent  = (float) y / pixels.length;
            System.out.printf("\rRendering %.2f percent done", percent*100);
        }
        System.out.print("\r\u001B[2KRendering finished");
        System.out.flush();
        return output.toString();
    }

    public static BufferedImage resizeImageFont(BufferedImage image){
        Graphics orgGraphics = image.createGraphics();
        FontMetrics fm = orgGraphics.getFontMetrics(font);
        int fontX = fm.stringWidth(" ");
        int fontY = fm.getHeight();
        float fontRatio = (float) fontY / fontX;
        int x = image.getWidth();
        int y = (int) (image.getHeight() / fontRatio);
        BufferedImage output = new BufferedImage(x, y, BufferedImage.TYPE_INT_ARGB);
        output.createGraphics().drawImage(image, 0, 0, x, y, null);

        System.out.println("Original size was X: "+image.getWidth()+" Y: "+image.getHeight()+", new size is X: "+x+" Y: "+y);
        return output;
    }

    public static char[] getValidCharacters(File file){
        List<Character> validCharacterList = new ArrayList<>();
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        while(scanner.hasNextLine()){
            char[] chars = scanner.nextLine().toCharArray();
            for (int i = 0; i < chars.length; i++) {
                validCharacterList.add(chars[i]);
            }
        }

        char[] finalOutput = new char[validCharacterList.size()];
        for (int i = 0; i < finalOutput.length; i++) {
            finalOutput[i] = validCharacterList.get(i);
        }
        return finalOutput;
    }

    public static BufferedImage resizeImage(BufferedImage img, float scale){
        BufferedImage result = new BufferedImage((int) (img.getWidth()*scale), (int) (img.getWidth()*scale), BufferedImage.TYPE_INT_ARGB);
        result.createGraphics().drawImage(img, 0, 0, result.getWidth(), result.getHeight(), null);
        return result;
    }

    public static BufferedImage resizeImage(BufferedImage img, float scaleX, float scaleY){
        BufferedImage result = new BufferedImage((int) (img.getWidth()*scaleX), (int) (img.getWidth()*scaleY), BufferedImage.TYPE_INT_ARGB);
        result.createGraphics().drawImage(img, 0, 0, result.getWidth(), result.getHeight(), null);
        return result;
    }
}
