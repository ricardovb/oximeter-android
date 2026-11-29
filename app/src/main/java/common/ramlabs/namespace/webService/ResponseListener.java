package common.ramlabs.namespace.webService;

public interface ResponseListener<T> {

    void onSuccess(T data);

    void onError();
}
