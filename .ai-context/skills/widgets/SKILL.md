---
name: widgets
description: "The pluggable and custom widgets installed in THIS project and how to write them in MDL — Column chart, Bar chart, Line chart, Area chart, Pie chart, Time series, Heat map, Bubble chart, Drop-down sort, Check-box filter, Drop down filter, Drop down sort and 12 more. Use before placing any PLUGGABLEWIDGET or CUSTOMWIDGET on a page, or when a widget's property names, enumeration values or child blocks need checking."
---

# Widgets in this project

Generated from the `.mpk` files in `widgets/` by `mxcli widget docs` and by
`refresh catalog`. One file per widget holds its full property table, child
slots and object lists — **read the file for the widget you are placing**, not
this page.

| Prefix | Name | Widget ID | Display Name | Props |
|--------|------|-----------|--------------|-------|
| `CUSTOMWIDGET` | [COLUMNCHART](columnchart.md) | `com.mendix.widget.custom.ColumnChart.ColumnChart` | Column chart | 0 |
| `CUSTOMWIDGET` | [BARCHART](barchart.md) | `com.mendix.widget.custom.BarChart.BarChart` | Bar chart | 0 |
| `CUSTOMWIDGET` | [LINECHART](linechart.md) | `com.mendix.widget.custom.LineChart.LineChart` | Line chart | 0 |
| `CUSTOMWIDGET` | [AREACHART](areachart.md) | `com.mendix.widget.custom.AreaChart.AreaChart` | Area chart | 0 |
| `CUSTOMWIDGET` | [PIECHART](piechart.md) | `com.mendix.widget.custom.PieChart.PieChart` | Pie chart | 0 |
| `CUSTOMWIDGET` | [TIMESERIES](timeseries.md) | `com.mendix.widget.custom.TimeSeries.TimeSeries` | Time series | 0 |
| `CUSTOMWIDGET` | [HEATMAP](heatmap.md) | `com.mendix.widget.custom.HeatMap.HeatMap` | Heat map | 0 |
| `CUSTOMWIDGET` | [BUBBLECHART](bubblechart.md) | `com.mendix.widget.custom.BubbleChart.BubbleChart` | Bubble chart | 0 |
| `CUSTOMWIDGET` | [CUSTOMDROPDOWNSORT](customdropdownsort.md) | `com.mendix.widget.custom.dropdownsort.DropDownSort` | Drop-down sort | 0 |
| `CUSTOMWIDGET` | [CHECKBOXFILTER](checkboxfilter.md) | `com.mendix.widget.custom.listviewcontrols.CheckBoxFilter` | Check-box filter | 0 |
| `CUSTOMWIDGET` | [LISTVIEWCONTROLSDROPDOWNFILTER](listviewcontrolsdropdownfilter.md) | `com.mendix.widget.custom.listviewcontrols.DropDownFilter` | Drop down filter | 0 |
| `CUSTOMWIDGET` | [LISTVIEWCONTROLSDROPDOWNSORT](listviewcontrolsdropdownsort.md) | `com.mendix.widget.custom.listviewcontrols.DropDownSort` | Drop down sort | 0 |
| `CUSTOMWIDGET` | [TEXTBOXSEARCH](textboxsearch.md) | `com.mendix.widget.custom.listviewcontrols.TextBoxSearch` | Text box search | 0 |
| `CUSTOMWIDGET` | [PAGINATION](pagination.md) | `com.mendix.widget.custom.listviewcontrols.Pagination` | Pagination | 0 |
| `CUSTOMWIDGET` | [HEADERSORT](headersort.md) | `com.mendix.widget.custom.listviewcontrols.HeaderSort` | Header sort | 0 |
| `CUSTOMWIDGET` | [MAPS](maps.md) | `com.mendix.widget.custom.Maps.Maps` | Maps | 0 |
| `CUSTOMWIDGET` | [MOBILEFEATURES](mobilefeatures.md) | `MobileFeatures.widget.MobileFeatures` | Mobile Features | 0 |
| `CUSTOMWIDGET` | [PROGRESSBAR](progressbar.md) | `com.mendix.widget.custom.progressbar.ProgressBar` | Progress Bar | 0 |
| `CUSTOMWIDGET` | [PROGRESSCIRCLE](progresscircle.md) | `com.mendix.widget.custom.progresscircle.ProgressCircle` | Progress circle | 0 |
| `CUSTOMWIDGET` | [SPRINTRFEEDBACKWIDGET](sprintrfeedbackwidget.md) | `com.mendix.widget.custom.SprintrFeedbackWidget` | Feedback & Collaboration Widget | 0 |
| `CUSTOMWIDGET` | [STARRATING](starrating.md) | `com.mendix.widget.custom.starrating.StarRating` | Star rating | 0 |
| `CUSTOMWIDGET` | [SWITCH](switch.md) | `com.mendix.widget.custom.switch.Switch` | Switch | 0 |
| `PLUGGABLEWIDGET` | [NATIVEFEEDBACK](nativefeedback.md) | `com.mendix.widget.native.feedback.Feedback` | Feedback | 0 |
| `PLUGGABLEWIDGET` | [NATIVEMAPS](nativemaps.md) | `com.mendix.widget.native.maps.Maps` | Maps | 12 |

## Usage in MDL

```sql
-- React pluggable widgets
PLUGGABLEWIDGET 'com.mendix.widget.custom.badge.Badge' badge1

-- Legacy custom widgets
CUSTOMWIDGET 'com.company.OldWidget' legacy1
```

## When these files are not enough

They are a snapshot: a widget upgraded since the last `refresh catalog` is
described here as it was, not as it is. For the same data read live from the
`.mpk`, plus the dynamic visibility rules that are not rendered here at all:

```bash
mxcli widget describe <name> -p <app.mpr>    # e.g. datagrid, combobox
mxcli widget list -p <app.mpr>               # every widget, one line each
```

Prefer `describe` when a property does not behave as this file says it should.
