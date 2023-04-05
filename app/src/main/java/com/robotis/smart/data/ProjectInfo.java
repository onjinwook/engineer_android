package com.robotis.smart.data;

import java.util.ArrayList;

/**
 * Created by user on 2018-02-09.
 */

public class ProjectInfo {
    public String levelName;
    public ArrayList<String> folderNameList;
    public ArrayList<String> titleNameList;

    public ProjectInfo(String levelName) {
        this.levelName = levelName;
        folderNameList = new ArrayList<>();
        titleNameList = new ArrayList<>();
    }
}