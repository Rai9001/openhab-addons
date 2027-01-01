/*
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.mielecloud.internal.webservice.api.json;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

/**
 * JSON DTO representing the filling levels of a Miele device.
 *
 * @author Contributors - Initial contribution
 */
@NonNullByDefault
public class FillingLevels {
    @Nullable
    @SerializedName("twinDosContainer1FillingLevel")
    private Integer twindos1;

    @Nullable
    @SerializedName("twinDosContainer2FillingLevel")
    private Integer twindos2;

    @Nullable
    public Integer getTwindos1() {
        return twindos1;
    }

    @Nullable
    public Integer getTwindos2() {
        return twindos2;
    }
}
