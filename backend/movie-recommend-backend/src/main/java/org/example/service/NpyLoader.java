package org.example.service;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class NpyLoader {
    public static float[][] readFloat2D(InputStream is) throws IOException {
        DataInputStream dis = new DataInputStream(is);
        byte[] header = new byte[128];
        dis.read(header);

        int[] shape = parseShape(header);
        int rows = shape[0];
        int cols = shape[1];

        float[][] data = new float[rows][cols];
        ByteBuffer bb = ByteBuffer.allocate(4 * cols).order(ByteOrder.LITTLE_ENDIAN);

        for (int i = 0; i < rows; i++) {
            byte[] buf = new byte[4 * cols];
            dis.readFully(buf);
            bb.clear();
            bb.put(buf);
            bb.rewind();
            for (int j = 0; j < cols; j++) {
                data[i][j] = bb.getFloat();
            }
        }
        return data;
    }

    private static int[] parseShape(byte[] header) {
        String s = new String(header);
        int shapeStart = s.indexOf("(");
        int shapeEnd = s.indexOf(")");
        String shapeStr = s.substring(shapeStart + 1, shapeEnd);
        String[] parts = shapeStr.split(",");
        int[] shape = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            shape[i] = Integer.parseInt(parts[i].trim());
        }
        return shape;
    }
}