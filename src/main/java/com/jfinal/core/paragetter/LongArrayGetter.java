/**
 * Copyright (c) 2011-2023, 玛雅牛 (myaniu AT gmail.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jfinal.core.paragetter;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import com.alibaba.fastjson2.JSONObject;
import com.jfinal.core.Action;
import com.jfinal.core.ActionHandler;
import com.jfinal.core.Controller;
import com.jfinal.kit.StrKit;

public class LongArrayGetter extends ParaGetter<Long[]> {

	public LongArrayGetter(String parameterName, String defaultValue) {
		super(parameterName, defaultValue);
	}

	@Override
	public Long[] get(Action action, Controller c) {
		String paraName = getParameterName();
		Long[] ret = null;
		if (ActionHandler.resolveJson && c.isJsonRequest()) {
			JsonRequest jsonRequest = (JsonRequest) c.getRequest();
			JSONObject jsonObject = jsonRequest.getJSONObject();
			if (jsonObject != null && jsonObject.containsKey(paraName)) {
				Object values = jsonObject.get(paraName);
				if (values != null) {
					if (values instanceof String) {
						ret = to(values.toString());
					} else if (values instanceof List) {
						ret = toLongArray((List<?>) values);
					} else if (values instanceof String[]) {
						ret = (Long[]) values;
					}
				}
			}
		} else {
			ret = c.getParaValuesToLong(paraName);
		}
		if (null == ret) {
			ret = this.getDefaultValue();
		}
		return ret;
	}

	private Long[] toLongArray(List<?> values) {
		Long[] result = new Long[values.size()];
		int i = 0;
		for (Object value : values) {
			if (value == null || value instanceof Long) {
				result[i++] = (Long) value;
			} else if (value instanceof Integer) {
				result[i++] = ((Integer) value).longValue();
			} else if (value instanceof BigInteger && ((BigInteger) value).bitLength() < Long.SIZE) {
				// Fastjson2 可能将 Long.MIN_VALUE 解析为 BigInteger
				result[i++] = ((BigInteger) value).longValue();
			} else {
				throw new ArrayStoreException(value.getClass().getName());
			}
		}
		return result;
	}

	@Override
	protected Long[] to(String v) {
		if (StrKit.notBlank(v)) {
			String[] ss = v.split(",");
			List<Long> ls = new ArrayList<>(ss.length);
			for (String s : ss) {
				if (StrKit.notBlank(s)) {
					ls.add(Long.parseLong(s.trim()));
				}
			}
			return ls.toArray(new Long[0]);
		}
		return null;
	}
}
