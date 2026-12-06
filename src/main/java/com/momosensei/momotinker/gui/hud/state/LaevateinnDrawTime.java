package com.momosensei.momotinker.gui.hud.state;

public record LaevateinnDrawTime() {
    public static float stage;
    public static float charging;
    public static boolean charging_usage;

    public static void setStagePercentage(float f){
        stage =f;
    }
    public static float getStagePercentage(){
        return stage;
    }

    public static void setChargingPercentage(float f){
        charging =f;
    }
    public static float getChargingPercentage(){
        return charging;
    }

    public static void setChargingUsageBoolean(boolean b){
        charging_usage =b;
    }
    public static boolean getChargingUsageBoolean(){
        return charging_usage;
    }

}
