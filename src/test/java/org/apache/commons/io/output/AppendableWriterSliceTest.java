/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.io.output;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

/**
 * Tests string range validation before {@link AppendableWriter} invokes a destination.
 */
class AppendableWriterSliceTest {

    @Test
    void testInvalidStringSlicesDoNotReachDestination() throws IOException {
        try (ProxyWriter destination = new ProxyWriter(new StringWriter()) {
            @Override
            protected void beforeWrite(final int count) throws IOException {
                throw new IOException("Destination unavailable");
            }
        }; AppendableWriter<ProxyWriter> writer = new AppendableWriter<>(destination)) {
            assertThrows(IndexOutOfBoundsException.class, () -> writer.write("xy", 1, Integer.MAX_VALUE));
            assertThrows(IndexOutOfBoundsException.class, () -> writer.write("xy", -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> writer.write("xy", 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> writer.write("xy", 2, 1));
            assertThrows(NullPointerException.class, () -> writer.write((String) null, 0, 0));
            assertThrows(IOException.class, () -> writer.write("xy", 0, 1));
        }
    }

    @Test
    void testStringSlicesAtBoundary() throws IOException {
        final StringBuilder target = new StringBuilder();
        try (AppendableWriter<StringBuilder> writer = new AppendableWriter<>(target)) {
            writer.write("xyz", 1, 2);
            writer.write("xyz", 3, 0);
            assertEquals("yz", target.toString());
        }
    }
}
