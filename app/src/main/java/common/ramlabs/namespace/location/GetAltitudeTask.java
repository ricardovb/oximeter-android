package common.ramlabs.namespace.location;

import android.location.Location;
import android.os.AsyncTask;
import android.os.Handler;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;
import java.io.InputStream;

public class GetAltitudeTask extends AsyncTask<Void, Void, Location> {

    private final Location _location;
    private final Handler _mHandler;

    public static Location LastSettedLocation;

    public GetAltitudeTask(Location location, Handler mHandler) {
        super();
        _location = location;
        _mHandler = mHandler;
    }

    @Override
    protected Location doInBackground(Void... params) {
        try {
            Thread.currentThread().setName("GetAltitudeTask");

            try {

                final double altitude = getElevationFromGoogleMaps(
                        _location.getLongitude(),
                        _location.getLatitude());

                //Log.i(TAG,"commitLocation2 altitude getted.. , altitude: "+ altitude);

                if (!Double.isNaN(altitude)) {
                    if (altitude > 0) {
                        //BUGGY CODE BarometerEngine.SetPreciseAltitude
//					        	if (BarometerEngine.IsReady())
//					        		BarometerEngine.SetPreciseAltitude((int)altitude);

                        _location.setAltitude(altitude);
                        //Log.i(TAG,"CommitLocationTask2 altitude setted.. , altitude: "+ altitude);
                    }
                }

            } catch (Exception ex) {
                //Log.e(TAG, "Error on CommitLocationTask2.getAltitude,  "+ ex.getMessage());
            }
        } catch (Exception ex) {
            //Log.e(TAG, "Error on CommitLocationTask2.doInBackground, err: "+ ex.getMessage());
        }

        return _location;
    }

    @Override
    protected void onPostExecute(Location location) {
        try {
            if ((!location.hasAltitude()) || (location.getAltitude() < 1)) {
                //showSetAltitude ();
                _mHandler.sendEmptyMessage(-1);
                return;
            }

            System.gc();
            //Log.i(TAG, "CommitLocationTask2.onPostExecute, altitude: "+ (int) location.getAltitude());

            //commitLocation (location);
            _mHandler.sendEmptyMessage(0);

            LastSettedLocation = location;

        } catch (Exception ex) {
            //Log.e(TAG, "Error on CommitLocationTask2.onPostExecute, err: "+ ex.getMessage());
            _mHandler.sendEmptyMessage(-1);
        }
    }

    private double getElevationFromGoogleMaps(double longitude,
                                              double latitude) {
        double result = Double.NaN;
        HttpClient httpClient = new DefaultHttpClient();
        HttpContext localContext = new BasicHttpContext();
        String url = "http://maps.googleapis.com/maps/api/elevation/"
                + "xml?locations=" + String.valueOf(latitude) + ","
                + String.valueOf(longitude) + "&sensor=true";
        HttpGet httpGet = new HttpGet(url);
        try {
            HttpResponse response = httpClient.execute(httpGet,
                    localContext);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream content = entity.getContent();
                int r;
                StringBuilder respStr = new StringBuilder();
                while ((r = content.read()) != -1)
                    respStr.append((char) r);
                String tagOpen = "<elevation>";
                String tagClose = "</elevation>";
                if (respStr.indexOf(tagOpen) != -1) {
                    int start = respStr.indexOf(tagOpen) + tagOpen.length();
                    int end = respStr.indexOf(tagClose);
                    String value = respStr.substring(start, end);
                    result = Double.parseDouble(value);
                }
                content.close();
            }
        } catch (ClientProtocolException e) {
            //Log.e(TAG,"Error on getElevationFromGoogleMaps2.ClientProtocolException, err: "+ e.getMessage());
        } catch (IOException e) {
            //Log.e(TAG,"Error on getElevationFromGoogleMaps2.IOException, err: "+ e.getMessage());
        }

        return result;
    }
}