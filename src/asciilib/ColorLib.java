package asciilib;

import java.awt.*;

public class ColorLib {
    public static String get24bitColorForegroundString(Color color){
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        String output = "\u001b[38;2;"+r+";"+g+";"+b+"m";
        return output.substring(0);
    }
    public static String get24bitColorBackgroundString(Color color){
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        String output = "\u001b[48;2;"+r+";"+g+";"+b+"m";
        return output.substring(0);
    }
    //public static final String ansiReset = "\u001b[0m";
    //public static final String ansiReset ="\u001B[39m\u001B[49m";
    public static final String ansiReset = get24bitColorBackgroundString(Color.BLACK) + get24bitColorForegroundString(Color.BLACK);
}
