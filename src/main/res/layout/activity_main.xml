<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://android.com"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Coefficient Calculator"
            android:textSize="22sp"
            android:textStyle="bold" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp"
            android:text="Belt Scale · Span Correction"
            android:textColor="#666666" />

        <EditText
            android:id="@+id/etTagId"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Tag ID (Optional)" />

        <EditText
            android:id="@+id/etTolerance"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Tolerance (±%)"
            android:inputType="numberDecimal"
            android:text="0.5" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Test 1 (Init = 1.000)"
            android:textStyle="bold" />

        <EditText
            android:id="@+id/etOldCoef1"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Old Coef (K1) - Default 1.0"
            android:inputType="numberDecimal" />

        <EditText
            android:id="@+id/etActual1"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Actual (kg)"
            android:inputType="numberDecimal" />

        <EditText
            android:id="@+id/etDisplay1"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Display (kg)"
            android:inputType="numberDecimal" />

        <Button
            android:id="@+id/btnToggleTest2"
            style="?android:attr/borderlessButtonStyle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="+ Add Test 2"
            android:textColor="#1976D2" />

        <LinearLayout
            android:id="@+id/layoutTest2"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:visibility="gone">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Test 2"
                android:textStyle="bold" />

            <EditText
                android:id="@+id/etActual2"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:hint="Actual 2 (kg)"
                android:inputType="numberDecimal" />

            <EditText
                android:id="@+id/etDisplay2"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:hint="Display 2 (kg)"
                android:inputType="numberDecimal" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnCalculate"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:layout_weight="1"
                android:text="Calculate" />

            <Button
                android:id="@+id/btnReset"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:text="Reset" />
        </LinearLayout>

        <TextView
            android:id="@+id/tvResult"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="20dp"
            android:background="#F5F5F5"
            android:padding="12dp"
            android:text="Hasil akan muncul di sini..."
            android:textSize="15sp" />

    </LinearLayout>
</ScrollView>
