package com.cybershield.ai.network;

/**
 * Generic main-thread callback interface for asynchronous API and repository calls.
 */
public interface ApiCallback<T> {
    void onSuccess(T result);
    void onError(String errorMessage);
}
