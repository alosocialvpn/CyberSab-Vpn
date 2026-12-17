package com.cybersabvpn.sabdevz.thread;

import android.os.AsyncTask;

import com.v2ray.ang.handler.SettingsManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
// TODO: Sabrina Devz PROJECTS


public class ExpireDateV2ray extends AsyncTask<String, String, String> {
    // TODO: Sabrina Devz PROJECTS
    private final String URL_JSON;
    private ExpireDateListener listener;

    public interface ExpireDateListener {
        void onExpireDate(String expire_date);

        void onDeviceNotMatch();

        void onAuthFailed();

        void onError();
    }

    // TODO: Sabrina Devz PROJECTS
    public ExpireDateV2ray(String URL_JSON, ExpireDateListener listener) {
        this.URL_JSON = URL_JSON;
        this.listener = listener;
    }

    public void start() {
        execute(URL_JSON);
    }

    // TODO: Sabrina Devz PROJECTS
    @Override
    protected String doInBackground(String[] p1) {
        try {
            StringBuilder sb = new StringBuilder();
            String url = p1[0];
            URL mURL = new URL(url);

            // TODO: Sabrina Devz PROJECTS
            // Fixed port: 10809 is the HTTP proxy port for V2Ray in this project.
            // Imbes na hardcoded 10809:
            int port = SettingsManager.INSTANCE.getHttpPort();
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", port));
            HttpURLConnection connection;
            connection = (HttpURLConnection) mURL.openConnection(proxy);
// TODO: Sabrina Devz PROJECTS
            connection.setConnectTimeout(60000);
            connection.setReadTimeout(60000);
            connection.addRequestProperty("Accept-Language", "en-US,en;q=0.8");
            connection.addRequestProperty("User-Agent", "Mozilla");
            connection.addRequestProperty("Referer", "google.com");

            InputStream input = connection.getInputStream();
            Reader reader = new BufferedReader(new InputStreamReader(input));
            char[] buf = new char[1024];
            while (true) {
                int read = reader.read(buf);
                if (read <= 0) {
                    break;
                }
                sb.append(buf, 0, read);
            }
// TODO: Sabrina Devz PROJECTS
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_OK) {
                return sb.toString();
            } else {
                StringBuilder sb1 = new StringBuilder();
                String newUrl = connection.getHeaderField("Location");
                String cookies = connection.getHeaderField("Set-Cookie");
                // TODO: Sabrina Devz PROJECTS
                connection = (HttpURLConnection) new URL(newUrl).openConnection(proxy);
                connection.setConnectTimeout(60000);
                connection.setReadTimeout(60000);
                connection.setRequestProperty("Cookie", cookies);
                connection.addRequestProperty("Accept-Language", "en-US,en;q=0.8");
                connection.addRequestProperty("User-Agent", "Mozilla");
                connection.addRequestProperty("Referer", "google.com");

                InputStream input1 = connection.getInputStream();
                Reader reader1 = new BufferedReader(new InputStreamReader(input1));
                char[] buf1 = new char[1024];
                while (true) {
                    int read1 = reader1.read(buf1);
                    if (read1 <= 0) {
                        break;
                    }
                    sb1.append(buf1, 0, read1);
                }
                return sb1.toString();
            }
        } catch (Exception e) {
            return "error " + e.getMessage();
        }
// TODO: Sabrina Devz PROJECTS
    }

    // TODO: Sabrina Devz PROJECTS
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (result != null) {
            if (result.startsWith("error")) {
                listener.onError();
            } else {
                try {
                    JSONObject js = new JSONObject(result);
                    if (js.has("auth")) if (!js.getBoolean("auth")) {
                        listener.onAuthFailed();
                        return;
                    }
                    if (js.getString("device_match").equals("none")) {
                        listener.onAuthFailed();
                        return;
                    }
                    if (js.getString("device_match").equals("false")) {
                        listener.onDeviceNotMatch();
                        return;
                    }
                    listener.onExpireDate(js.getString("expiry"));
                } catch (Exception e) {
                    listener.onError();
                }
            }
        }
    }
    // TODO: Sabrina Devz PROJECTS
}
