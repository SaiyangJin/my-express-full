package com.github.computer114514.organ.service;

import cn.hutool.core.convert.Convert;
import lombok.Data;

@Data
public class Apple {
    private String color;
    private String size="1";
    private String weight="1";
    private PackageBox packageBox;

    public String calculateP() {
        //计算密度
        return Convert.toStr(this.weight) + "/" + Convert.toStr(this.size);
    }

}
