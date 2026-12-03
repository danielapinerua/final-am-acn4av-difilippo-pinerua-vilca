package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.network;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Asynchronous HTTP helper. Results are delivered through {@link Callback} on
 * an OkHttp background thread; callers must marshal UI updates themselves.
 */
public class PetsApiClient {

    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception e);
    }

    private interface Parser<T> {
        T parse(String body) throws Exception;
    }

    private static final String DOGS_URL = "https://dog.ceo/api/breeds/image/random/";
    private static final String CATS_URL = "https://api.thecatapi.com/v1/images/search?limit=";

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .build();

    public Call fetchRandomDogs(int count, Callback<List<String>> callback) {
        return enqueue(DOGS_URL + count, PetsApiClient::parseDogs, callback);
    }

    public Call fetchRandomCats(int count, Callback<List<String>> callback) {
        return enqueue(CATS_URL + count, PetsApiClient::parseCats, callback);
    }

    private <T> Call enqueue(String url, Parser<T> parser, Callback<T> callback) {
        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .get()
                .build();

        Call call = client.newCall(request);
        call.enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (Response closed = response) {
                    if (!closed.isSuccessful()) {
                        callback.onError(new IOException("HTTP " + closed.code()));
                        return;
                    }
                    ResponseBody body = closed.body();
                    if (body == null) {
                        callback.onError(new IOException("Empty response body"));
                        return;
                    }
                    callback.onSuccess(parser.parse(body.string()));
                    System.out.println("termino el fetch");
                } catch (Exception e) {
                    callback.onError(e);
                }
            }
        });
        return call;
    }

    private static List<String> parseDogs(String body) throws JSONException {
        List<String> urls = new ArrayList<>();
        JSONArray array = new JSONObject(body).getJSONArray("message");
        for (int i = 0; i < array.length(); i++) {
            addUrl(urls, array.optString(i, null));
        }
        return urls;
    }

    private static List<String> parseCats(String body) throws JSONException {
        List<String> urls = new ArrayList<>();
        JSONArray array = new JSONArray(body);
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object != null) {
                addUrl(urls, object.optString("url", null));
            }
        }
        return urls;
    }

    private static void addUrl(List<String> urls, String url) {
        if (url != null && url.startsWith("https://")) {
            urls.add(url);
        }
    }
}
