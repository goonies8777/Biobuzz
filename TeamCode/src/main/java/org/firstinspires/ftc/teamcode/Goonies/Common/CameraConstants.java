package org.firstinspires.ftc.teamcode.Goonies.Common;

public class CameraConstants {
    /**
     * HuskyLens Tag IDs for the Hive AprilTags by alliance and field side.
     */
    public static final int[] RED_GARDENSIDE_HIVE_TAG_IDS = { 5, 6, 7, 8 };
    public static final int[] BLUE_GARDENSIDE_HIVE_TAG_IDS = { 9, 10, 11, 12 };
    public static final int[] RED_BACKSIDE_HIVE_TAG_IDS = { 1, 2, 3, 4 };
    public static final int[] BLUE_BACKSIDE_HIVE_TAG_IDS = { 13, 14, 15, 16 };
    public static final int[] RED_ALL_HIVE_TAG_IDS = { 1, 2, 3, 4, 5, 6, 7, 8 };
    public static final int[] BLUE_ALL_HIVE_TAG_IDS = { 9, 10, 11, 12, 13, 14, 15, 16 };

    /** Delay between HuskyLens I2C reads while polling in autonomous. */
    public static final long CAMERA_POLL_INTERVAL_MS = 50;

    /** Number of consecutive frames a matching tag must be seen before triggering a shot. */
    public static final int REQUIRED_CONSECUTIVE_DETECTIONS = 2;

    /** Number of consecutive frames without a matching tag before stopping shooting. */
    public static final int REQUIRED_CONSECUTIVE_MISSES = 2;

    public static int[] getBacksideHiveTagIds(AllianceColor alliance) {
        if (alliance == AllianceColor.RED) {
            return RED_BACKSIDE_HIVE_TAG_IDS;
        }
        if (alliance == AllianceColor.BLUE) {
            return BLUE_BACKSIDE_HIVE_TAG_IDS;
        }
        return new int[0];
    }

    public static int[] getGardenSideHiveTagIds(AllianceColor alliance) {
        if (alliance == AllianceColor.RED) {
            return RED_GARDENSIDE_HIVE_TAG_IDS;
        }
        if (alliance == AllianceColor.BLUE) {
            return BLUE_GARDENSIDE_HIVE_TAG_IDS;
        }
        return new int[0];
    }

    public static int[] getAllHiveTagIds(AllianceColor alliance) {
        if (alliance == AllianceColor.RED) {
            return RED_ALL_HIVE_TAG_IDS;
        }
        if (alliance == AllianceColor.BLUE) {
            return BLUE_ALL_HIVE_TAG_IDS;
        }
        return new int[0];
    }
}
