package com.revshop.config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggerConfig {
    private static Logger logger;
    private LoggerConfig(){}
    public static Logger getLogger(Class<?> clas){

        return LoggerFactory.getLogger(clas);
    }

}
