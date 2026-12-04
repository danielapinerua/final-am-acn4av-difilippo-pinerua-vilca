package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.tasks;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.ImageView;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class ImageDownloadTask extends AsyncTask<String, Void, Bitmap> {

    private static final String TAG = "ImageDownloadTask";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .build();

    private final ImageView imageView;
    private final int targetWidthPx;

    public ImageDownloadTask(ImageView imageView, int targetWidthPx) {
        this.imageView = imageView;
        this.targetWidthPx = targetWidthPx;
    }

    @Override
    protected Bitmap doInBackground(String... urls) {
        if (urls == null || urls.length == 0 || urls[0] == null) {
            return null;
        }

        try {
            Request request = new Request.Builder()
                    .url(urls[0])
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {

                if (!response.isSuccessful()) {
                    throw new IOException("HTTP " + response.code());
                }

                ResponseBody body = response.body();

                if (body == null) {
                    throw new IOException("Empty response body");
                }

                return decodeSampled(body.bytes(), targetWidthPx);
            }

        } catch (Exception e) {
            Log.e(TAG, "Download failed: " + urls[0], e);
            return null;
        }
    }

    private Bitmap decodeSampled(byte[] bytes, int targetWidth) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;

        BitmapFactory.decodeByteArray(
                bytes, 0, bytes.length, bounds
        );

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = calculateInSampleSize(
                bounds.outWidth, targetWidth
        );

        return BitmapFactory.decodeByteArray(
                bytes, 0, bytes.length, options
        );
    }

    private int calculateInSampleSize(int width, int targetWidth) {
        int sample = 1;

        while (width / (sample * 2) >= targetWidth) {
            sample *= 2;
        }

        return sample;
    }

    @Override
    protected void onPostExecute(Bitmap bitmap) {
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        }
    }
}
