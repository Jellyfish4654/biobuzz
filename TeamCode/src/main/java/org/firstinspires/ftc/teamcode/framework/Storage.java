package org.firstinspires.ftc.teamcode.framework;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

@Configurable
public class Storage {
    public static double balls = 0;
    
    
    public static final Pose
            DEFAULT_POSE = new Pose(59, 134, Math.toRadians(270)),
            FIELD_CENTER = new Pose(70.75, 70.75, 0);
    
    public static Pose poseBackup = DEFAULT_POSE;
    
    
    public static Alliance alliance = Alliance.UNKNOWN;
    public enum Alliance {
        UNKNOWN(-DEFAULT_POSE.heading()),
        RED(0),
        BLUE(Math.toRadians(180));
        
        public final double headingOffset; // TODO: check if these offsets work as intended
        
        Alliance(double headingOffset) {
            this.headingOffset = headingOffset;
        }
    }
    
    
    
    public static final Pose // Positions centered on the AprilTag clusters, when tipped up
            CELL_TAGS_RED_AUDIENCE = new Pose(57.7, 57.54),
            CELL_TAGS_RED_SCORING = new Pose(57.7, 83.92),
            CELL_TAGS_BLUE_AUDIENCE = new Pose(84.09, 57.54),
            CELL_TAGS_BLUE_SCORING = new Pose(84.09, 83.92);
    
    public static final Pose // Positions centered on the bottom lip, when tipped up
            CELL_LIP_RED_AUDIENCE = new Pose(57.7, 51.07),
            CELL_LIP_RED_SCORING = new Pose(57.7, 90.17),
            CELL_LIP_BLUE_AUDIENCE = new Pose(84.09, 51.07),
            CELL_LIP_BLUE_SCORING = new Pose(84.09, 90.17);
    
    
    // Picks the nearest alliance-specific cell, defaulting to red
    public static Pose targetCell(Pose robotPose) {
        Pose audience;
        Pose scoring;
        if (Storage.alliance == Storage.Alliance.BLUE) {
            audience = Storage.CELL_LIP_BLUE_AUDIENCE;
            scoring = Storage.CELL_LIP_BLUE_SCORING;
        } else { // defaults to red hive
            audience = Storage.CELL_LIP_RED_AUDIENCE;
            scoring = Storage.CELL_LIP_RED_SCORING;
        }
        
        return (robotPose.distance(audience) < robotPose.distance(scoring)) ? audience : scoring;
    }
    public static double targetCellDist(Pose robotPose) {
        return robotPose.distance(targetCell(robotPose));
    }
}
