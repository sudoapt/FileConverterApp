package com.eda.FileConverterApp.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@Setter
public class File {
    private final String fileName;
    private final String fileExtension;


}
