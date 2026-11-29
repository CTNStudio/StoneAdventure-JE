package ctn.stoneadventure.datagen.tool;

import java.util.LinkedHashMap;
import java.util.Map;

/** 生成物品模型属性条件到纹理后缀映射表的工具。 */
public class TextureMapBuilder {
	private static final String EMPTY_STRING = "";
	private static final float ROUNDING_FACTOR = 100.0F;
	private final Map<Float, String> textureMap;
	private final int maxCount;
	private final float correct;

	public TextureMapBuilder() {
		this(64);
	}

	public TextureMapBuilder(int maxCount) {
		if (maxCount <= 0) {
			throw new IllegalArgumentException("maxCount must be greater than 0");
		}

		this.textureMap = new LinkedHashMap<>();
		float correctValue = 1.0F;
		int digitCount = String.valueOf(maxCount).length();

		for (int digitIndex = 0; digitIndex < digitCount; digitIndex++) {
			correctValue *= 0.1F;
		}

		this.correct = correctValue;

		for (int index = 0; index < maxCount; index++) {
			this.textureMap.put(round(index * correctValue), "");
		}

		this.maxCount = maxCount;
	}

	/**
	 * 保留两位小数的取整。
	 *
	 * @param value 原值
	 * @return 取整后的值
	 */
	public static float round(float value) {
		return Math.round(value * 100.0F) / 100.0F;
	}

	//region 分组共享
	/**
	 * 按名称数组平铺整条映射表。
	 *
	 * @param names 纹理名数组
	 * @return 当前构建器
	 */
	public TextureMapBuilder sharing(String[] names) {
		validateNamesArray(names);
		int count = (int)round((float)this.maxCount / names.length);
		if (count == 0) {
			count = 1;
		}

		int index = 0;
		int nameIndex = 0;

		for (int groupCounter = 0; index < this.maxCount; groupCounter++) {
			String name = names[nameIndex];
			if (groupCounter == count && index > 0) {
				nameIndex = Math.min(nameIndex + 1, names.length - 1);
				groupCounter = 0;
			}

			this.textureMap.put(round(index * this.correct), name);
			index++;
		}

		return this;
	}

	private void validateNamesArray(String[] names) {
		if (names == null || names.length == 0) {
			throw new IllegalArgumentException("names array cannot be null or empty");
		}
	}

	public TextureMapBuilder sharing(int sharingCount) {
		return sharingInternal("", sharingCount);
	}

	private TextureMapBuilder sharingInternal(String prefix, int sharingCount) {
		validateSharingCount(sharingCount);
		int count = Math.max(1, Math.round((float)this.maxCount / sharingCount));
		int index = 0;
		int groupIndex = 0;

		for (int groupCounter = 0; index < this.maxCount; groupCounter++) {
			if (groupCounter == count && index > 0) {
				groupIndex = Math.min(groupIndex + 1, sharingCount - 1);
				groupCounter = 0;
			}

			String name = groupIndex != 0 ? prefix + groupIndex : "";
			this.textureMap.put(round(index * this.correct), name);
			index++;
		}

		return this;
	}

	private void validateSharingCount(int sharingCount) {
		if (sharingCount <= 0) {
			throw new IllegalArgumentException("sharingCount must be greater than 0");
		}
	}

	public TextureMapBuilder sharing(String additional, int sharingCount) {
		if (additional == null) {
			additional = "";
		}

		return sharingInternal(additional, sharingCount);
	}
	//endregion

	//region 头尾与区间
	public TextureMapBuilder sharingWithoutHeadAndTail(String[] names) {
		validateNamesArray(names);
		return this.maxCount <= 2 ? this : sharing(1, this.maxCount - 2, names);
	}

	public TextureMapBuilder sharing(int startIndex, int endIndex, String[] names) {
		validateNamesArray(names);
		validateIndexRange(startIndex, endIndex);
		int range = endIndex - startIndex + 1;
		int count = Math.max(1, Math.round((float)range / names.length));
		int index = startIndex;
		int nameIndex = 1;

		for (int groupCounter = 0; index <= endIndex; groupCounter++) {
			String name = names[nameIndex];
			if (groupCounter == count) {
				nameIndex++;
				groupCounter = 0;
			}

			this.textureMap.put(round(index * this.correct), name);
			index++;
		}

		return this;
	}

	private void validateIndexRange(int startIndex, int endIndex) {
		if (startIndex < 0 || endIndex >= this.maxCount || startIndex > endIndex) {
			throw new IllegalArgumentException("startIndex and endIndex must be valid range");
		}
	}

	public TextureMapBuilder sharingWithoutHeadAndTail(int sharingCount) {
		return sharingWithoutHeadAndTail("", sharingCount);
	}

	public TextureMapBuilder sharingWithoutHeadAndTail(String additional, int sharingCount) {
		if (additional == null) {
			additional = "";
		}

		return this.maxCount <= 2 ? this : sharing(1, this.maxCount - 2, additional, sharingCount);
	}

	public TextureMapBuilder sharing(int startIndex, int endIndex, String additional, int sharingCount) {
		if (additional == null) {
			additional = "";
		}

		return sharingInternal(startIndex, endIndex, additional, sharingCount);
	}

	private TextureMapBuilder sharingInternal(int startIndex, int endIndex, String prefix, int groupCount) {
		validateSharingCount(groupCount);
		validateIndexRange(startIndex, endIndex);
		int range = endIndex - startIndex + 1;
		int count = Math.max(1, Math.round((float)range / groupCount));
		int index = startIndex;
		int groupIndex = 1;

		for (int groupCounter = 0; index <= endIndex; groupCounter++) {
			if (groupCounter == count) {
				groupIndex++;
				groupCounter = 0;
			}

			String name = prefix + groupIndex;
			this.textureMap.put(round(index * this.correct), name);
			index++;
		}

		return this;
	}

	public TextureMapBuilder sharing(int startIndex, int endIndex, int sharingCount) {
		return sharingInternal(startIndex, endIndex, "", sharingCount);
	}

	public TextureMapBuilder head(String name) {
		this.textureMap.put(0.0F, name);
		return this;
	}

	public TextureMapBuilder tail(String name) {
		this.textureMap.put(round((this.maxCount - 1) * this.correct), name);
		return this;
	}
	//endregion

	//region 区间赋值
	public TextureMapBuilder set(float index1, float index2, String name) {
		if (index1 > index2) {
			float temp = index1;
			index1 = index2;
			index2 = temp;
		}

		int start = Math.round(index1 / this.correct);
		int end = Math.round(index2 / this.correct);

		for (int i = start; i < end; i++) {
			this.textureMap.put(round(i * this.correct), name);
		}

		return this;
	}

	public TextureMapBuilder set(int index, String name) {
		if (index < 0) {
			throw new IllegalArgumentException("index must be greater than or equal to 0");
		}

		return set(round(index * this.correct), name);
	}

	public TextureMapBuilder set(float index, String name) {
		this.textureMap.put(index, name);
		return this;
	}

	/**
	 * 输出构建好的映射表。
	 *
	 * @return 属性条件到纹理后缀的映射
	 */
	public Map<Float, String> builder() {
		return this.textureMap;
	}
	//endregion
}
