/*
 * Copyright Amazon.com Inc. or its affiliates. All Rights Reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 *
 */

/*
 * @test
 * @bug 8396837
 * @summary Unsafe getAndSetObject can crash on aarch64 with too large of an offset
 * @requires vm.debug
 * @run main/othervm -XX:TieredStopAtLevel=1 -Xcomp -XX:CompileOnly=TestUnsafeGetAndSet::test,sun.misc.Unsafe::getAndSetObject TestUnsafeGetAndSet dontFold
 *
 */

import java.lang.reflect.Field;
import sun.misc.Unsafe;


public class TestUnsafeGetAndSet {
    static final sun.misc.Unsafe UNSAFE;

    static final long OFFSET = 1L << 31;

    static {
        try {
            Field theUnsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            UNSAFE = (sun.misc.Unsafe) theUnsafe.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static void test(String dontFold) {
        Object o = new TestUnsafeGetAndSet();
        // Avoid constant folding so the call gets generated, yet we
        // can still pass an invalid value for the object, triggering
        // the crash.
        if (dontFold.equals("fold")) {
            UNSAFE.getAndSetObject(o, OFFSET, 1);
        }
    }

    public static void main(String[] args) throws Exception {
        test(args[0]);
    }
}
