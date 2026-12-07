package org.eclipse.dex.server.californium.ext;

public interface ServerRunEventListener {

    void onPreStart();
    void onAfterStart();
    
    void onPreStop();
    void onAfterStop();    
    
}