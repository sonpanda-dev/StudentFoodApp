package com.example.studentfood.presentation.ui.customview;

import androidx.annotation.NonNull;

import com.google.android.material.shape.EdgeTreatment;
import com.google.android.material.shape.ShapePath;

public class CurvedEdgeTreatment extends EdgeTreatment {

    private final float cradleRadius;
    private final float roundedCornerRadius;
    private final float cradleVerticalOffset;

    public CurvedEdgeTreatment(
            float cradleRadius,
            float roundedCornerRadius,
            float cradleVerticalOffset
    ) {
        this.cradleRadius = cradleRadius;
        this.roundedCornerRadius = roundedCornerRadius;
        this.cradleVerticalOffset = cradleVerticalOffset;
    }

    @Override
    public void getEdgePath(
            float length,
            float center,
            float interpolation,
            @NonNull ShapePath shapePath
    ) {

        float cradleR = cradleRadius * interpolation;
        float cornerR = roundedCornerRadius * interpolation;
        float verticalOffset = cradleVerticalOffset * interpolation;

        if (cradleR <= 0f) {
            shapePath.lineTo(length, 0);
            return;
        }

        if (verticalOffset >= cradleR) {
            shapePath.lineTo(length, 0);
            return;
        }

        float distanceBetweenCenters =
                cradleR + cornerR;

        float distanceY =
                verticalOffset + cornerR;

        float distanceX =
                (float) Math.sqrt(
                        distanceBetweenCenters * distanceBetweenCenters
                                - distanceY * distanceY
                );

        float leftRoundedCornerCenterX =
                center - distanceX;

        float rightRoundedCornerCenterX =
                center + distanceX;

        float cornerArcAngle =
                (float) Math.toDegrees(
                        Math.atan(distanceX / distanceY)
                );

        float cutoutArcOffset =
                90f - cornerArcAngle;

        shapePath.lineTo(leftRoundedCornerCenterX - cornerR, 0);

        shapePath.addArc(
                leftRoundedCornerCenterX - cornerR,
                0,
                leftRoundedCornerCenterX + cornerR,
                cornerR * 2,
                270,
                cornerArcAngle
        );

        shapePath.addArc(
                center - cradleR,
                -cradleR - verticalOffset,
                center + cradleR,
                cradleR - verticalOffset,
                180 - cutoutArcOffset,
                -(180 - cutoutArcOffset * 2)
        );

        shapePath.addArc(
                rightRoundedCornerCenterX - cornerR,
                0,
                rightRoundedCornerCenterX + cornerR,
                cornerR * 2,
                270 - cornerArcAngle,
                cornerArcAngle
        );

        shapePath.lineTo(length, 0);
    }
}