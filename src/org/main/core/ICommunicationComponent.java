package org.main.core;

import java.io.IOException;

public interface ICommunicationComponent {
    void init() throws IOException;
    void mainProcess() throws IOException;
    void destroy() throws IOException;
}
