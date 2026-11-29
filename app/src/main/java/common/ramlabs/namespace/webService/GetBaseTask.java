package common.ramlabs.namespace.webService;

import android.os.AsyncTask;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.util.HashMap;

public abstract class GetBaseTask<T> extends AsyncTask<Void, Void, T> {

    private static final String WS_URL = "http://worldsummits.net/service.asmx";
    public static final String NAMESPACE = "http://worldsummits.net/";

    protected String methodName = "";
    protected HashMap<String, String> settedParams;
    protected ResponseListener listener;

    public GetBaseTask() {
        super();
    }

    @Override
    protected T doInBackground(Void... params) {

        T results;
        Thread.currentThread().setName(this.getClass().getCanonicalName());

        try {

            SoapObject Request = new SoapObject(NAMESPACE, methodName);

            for (String paramName : settedParams.keySet()) {
                PropertyInfo pi = new PropertyInfo();
                pi.setName(paramName);
                pi.setValue(settedParams.get(paramName));
                pi.setType(String.class);
                Request.addProperty(pi);
            }

            SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            envelope.dotNet = true;
            envelope.setOutputSoapObject(Request);

            HttpTransportSE httpTransport = new HttpTransportSE(WS_URL);

            try {
                httpTransport.call(NAMESPACE + methodName, envelope);
                results = parseResults(envelope.getResponse().toString());
            } catch (Exception ex) {
                results = null;
            }

        } catch (Exception ex) {
            results = null;
        }

        return results;
    }

    protected abstract T parseResults(String response);

    @Override
    protected void onPostExecute(T results) {
        if (listener != null) {
            if (results != null) {
                listener.onSuccess(results);
            } else {
                listener.onError();
            }
        }
    }
}