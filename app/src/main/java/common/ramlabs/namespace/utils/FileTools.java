package common.ramlabs.namespace.utils;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;

public class FileTools {

    private static final String DEFAULT_ENCODING = "UTF-8";

    public static String readTextFile(InputStream inputStream) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        byte[] buf = new byte[1024];
        int len;

        try {
            while ((len = inputStream.read(buf)) != -1) {
                outputStream.write(buf, 0, len);
            }

            outputStream.close();
            inputStream.close();
        } catch (Exception ex) {
            Log.e("FileTools.readTextFile error: ", ex);
        }

        return outputStream.toString();
    }

    public static String readTextFile(String filePath) {
        try {
            File file = new File(filePath);

            if (file.exists()) {
                InputStream stream = new FileInputStream(file);
                return FileTools.readTextFile(stream);
            }
        } catch (Exception ex) {
            if (!filePath.endsWith(".log"))
                Log.e("FileTools.readTextFile 2 error: ", ex);
        }

        return "";
    }

    public static boolean writeTextFile(String data, String filePath) {
        return writeTextFile(data, filePath, DEFAULT_ENCODING);
    }

    public static boolean writeTextFile(String data, String filePath, String encoding) {
        try {
            File file = new File(filePath);
            Writer out = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(file), encoding));
            try {
                out.write(data);
            } finally {
                out.close();
            }
            return true;
        } catch (IOException ex) {
            if (!filePath.endsWith(".log"))
                Log.e("File write failed: ", ex);
            return false;
        }
    }

    public static void MoveToOlderFile(String filePath, String newfilePath) {
        try {
            final File file = new File(filePath);
            if (file.exists()) {
                if (file.length() > 65536) {
                    final File destFile = new File(newfilePath);
                    file.renameTo(destFile);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static String getImageBytes(String imagePath) {
        try {
            File imagefile = new File(imagePath);
            FileInputStream fis;
            try {
                fis = new FileInputStream(imagefile);
            } catch (FileNotFoundException e) {
                return "";
            }

            Bitmap bm = BitmapFactory.decodeStream(fis);

            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bm.compress(CompressFormat.JPEG, 70, stream);

            // get the base 64 string
            return android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.NO_WRAP);
        } catch (OutOfMemoryError | Exception e) {
//	        Log.e(Metrics.LOG_TAG, "Error on CustomPanelView.onDraw OutOfMemoryError", e);
        }

        return "";
    }

    //decodes image and scales it to reduce memory consumption
    public static Bitmap decodeScaledFile(File f, int maxSize) {
        try {
            //decode image size
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(new FileInputStream(f), null, o);

            int reqWidth = o.outWidth;
            int reqHeight = o.outHeight;

            if ((reqWidth > reqHeight) && (reqWidth > maxSize)) {
                reqHeight = (reqHeight * maxSize) / reqWidth;
                reqWidth = maxSize;
            } else if ((reqHeight >= reqWidth) && (reqHeight > maxSize)) {
                reqWidth = (reqWidth * maxSize) / reqHeight;
                reqHeight = maxSize;
            }

            //decode with inSampleSize
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = calculateInSampleSize(o, reqWidth, reqHeight);
            return BitmapFactory.decodeStream(new FileInputStream(f), null, o2);
        } catch (FileNotFoundException | OutOfMemoryError ignored) {

        }
        return null;
    }

    private static int calculateInSampleSize(
            BitmapFactory.Options options, int reqWidth, int reqHeight) {
        // Raw height and width of image
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {

            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            // Calculate the largest inSampleSize value that is a power of 2 and keeps both
            // height and width larger than the requested height and width.
            while ((halfHeight / inSampleSize) > reqHeight
                    && (halfWidth / inSampleSize) > reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }


//	//decodes image and scales it to reduce memory consumption
//	public static Bitmap getScaledBitmap2(String path, int newSize) {
//		try
//		{
//		    File image = new File(path);
//
//		    BitmapFactory.Options options = new BitmapFactory.Options();
//		    options.inJustDecodeBounds = true;
//		    options.inInputShareable = true;
//		    options.inPurgeable = true;
//
//		    BitmapFactory.decodeFile(image.getPath(), options);
//		    if ((options.outWidth == -1) || (options.outHeight == -1))
//		        return null;
//
//		    int originalSize = (options.outHeight > options.outWidth) ? options.outHeight
//		            : options.outWidth;
//
//		    BitmapFactory.Options opts = new BitmapFactory.Options();
//		    opts.inSampleSize = originalSize / newSize;
//
//		    Bitmap scaledBitmap = BitmapFactory.decodeFile(image.getPath(), opts);
//
//		    return scaledBitmap;
//		}
//		catch (OutOfMemoryError e) {
////	        Log.e(Metrics.LOG_TAG, "Error on PointOfInterestMgr(Resources res) OutOfMemoryError", e);
//  	    }
//   	    catch (Exception ex)
//   	    {
//   		  //Log.e(TAG, "Error on PointOfInterestMgr(Resources res), err: " + ex.getMessage());
//   	    }
//
//		return null;
//	}

    public static String getRealPathFromURI(Context context, Uri contentUri) {
        Cursor cursor = null;
        String path = "";

        try {
            String[] proj = {MediaStore.Images.Media.DATA};
            cursor = context.getContentResolver().query(contentUri, proj, null, null, null);
            if (cursor != null) {
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                cursor.moveToFirst();
                path = cursor.getString(column_index);
            }
        } catch (Exception ex) {
            path = "";
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return path;
    }

    public static long getDirSize(File dir) {

        if (dir.exists()) {
            long result = 0;

            if (dir.isDirectory()) {
                for (File file : dir.listFiles()) {
                    // Recursive call if it's a directory
                    if (file.isDirectory()) {
                        result += getDirSize(file);
                    } else {
                        // Sum the file size in bytes
                        result += file.length();
                    }
                }
            } else
                result += dir.length();

            return result; // return the file size
        }

        return 0;
    }

    public static void removeAllDir(File dir) {
        if (dir.exists()) {
            if (dir.isDirectory()) {
                for (File file : dir.listFiles()) {
                    // Recursive call if it's a directory
                    if (file.isDirectory()) {
                        removeAllDir(file);
                    } else {
                        file.delete();
                    }
                }
            }

            dir.delete();
        }
    }

    public static void copy(File src, File dst) throws IOException {
        InputStream in = new FileInputStream(src);
        OutputStream out = new FileOutputStream(dst);

        // Transfer bytes from in to out
        byte[] buf = new byte[1024];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }

        in.close();
        out.close();
    }
}
