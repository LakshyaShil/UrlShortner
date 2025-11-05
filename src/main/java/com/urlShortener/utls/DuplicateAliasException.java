package com.urlShortener.utls;

public class DuplicateAliasException extends RuntimeException{
    public DuplicateAliasException(String message){
        super(message);
    }
}
