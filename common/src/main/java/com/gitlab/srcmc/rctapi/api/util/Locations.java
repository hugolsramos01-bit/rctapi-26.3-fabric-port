/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 * 
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 * 
 * In short, you may share or modify the source code as you wish, as long as the
 * work stays under this license, and if you have modified the code, you must:
 * 
 *   (a) state your changes if you don't use an SVC like Git
 *   (b) list the original authors (as listed in the copyright at the top of
 *       this license)
 * 
 * When sharing binaries, you must adhere to a few more rules. Either:
 * 
 *   (a) your derivative work differs by at least 40% from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
package com.gitlab.srcmc.rctapi.api.util;

import org.jetbrains.annotations.NotNull;

public class Locations {
    /**
     * Creates a resource location path and prepends the defaultNamespace if the given
     * location does not define a namespace itself.
     * 
     * @param defaultNamespace Default namespace to prepend.
     * @param location Resource location path to convert.
     * @return Resource location path with namespace.
     */
    @NotNull
    public static String withNamespace(@NotNull String defaultNamespace, @NotNull String location) {
        if(location.indexOf(':') < 0) {
            location = defaultNamespace + ':' + location;
        }

        return location;
    }

    /**
     * Retrieves the path component of the given resource location path.
     * 
     * @param location Resource location path (potentially with namespace).
     * @return Path component of resource location path.
     */
    @NotNull
    public static String withoutNamespace(@NotNull String location) {
        int i = location.indexOf(':');

        if(i < 0) {
            return location;
        }

        return location.substring(i + 1);
    }
}
