/*

   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.

 */
package org.apache.batik.transcoder;

import org.apache.batik.bridge.DefaultExternalResourceSecurity;
import org.apache.batik.bridge.ExternalResourceSecurity;
import org.apache.batik.bridge.UserAgentAdapter;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.apache.batik.util.ParsedURL;
import org.junit.Assert;
import org.junit.Test;

public class ExternalResourcesBlockedByDefaultTestCase {
    private static final ParsedURL DOC = new ParsedURL("http://example.com/doc.svg");
    private static final ParsedURL OTHER_HOST = new ParsedURL("http://example.org/image.png");

    @Test
    public void testUserAgentAdapterRefusesOtherHost() {
        assertRefused(new UserAgentAdapter().getExternalResourceSecurity(OTHER_HOST, DOC));
    }

    @Test
    public void testTranscoderRefusesOtherHostWithoutHint() {
        PNGTranscoder t = new PNGTranscoder();
        assertRefused(((UserAgentAdapter) t.userAgent).getExternalResourceSecurity(OTHER_HOST, DOC));
    }

    @Test
    public void testTranscoderAllowsOtherHostWhenHintAllows() {
        PNGTranscoder t = new PNGTranscoder();
        t.addTranscodingHint(SVGAbstractTranscoder.KEY_ALLOW_EXTERNAL_RESOURCES, Boolean.TRUE);
        ((UserAgentAdapter) t.userAgent).getExternalResourceSecurity(OTHER_HOST, DOC).checkLoadExternalResource();
    }

    @Test
    public void testDataUrlAllowedWithoutDocumentUrl() {
        new DefaultExternalResourceSecurity(new ParsedURL("data:image/png;base64,AAAA"), null)
                .checkLoadExternalResource();
    }

    private static void assertRefused(ExternalResourceSecurity security) {
        try {
            security.checkLoadExternalResource();
        } catch (SecurityException e) {
            return;
        }
        Assert.fail("external resource from another host was allowed");
    }
}
