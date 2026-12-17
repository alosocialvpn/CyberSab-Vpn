package org.github.mikephil.charting.interfaces.dataprovider;

import org.github.mikephil.charting.components.YAxis;
import org.github.mikephil.charting.data.LineData;

public interface LineDataProvider extends BarLineScatterCandleBubbleDataProvider {

    LineData getLineData();

    YAxis getAxis(YAxis.AxisDependency dependency);
}
