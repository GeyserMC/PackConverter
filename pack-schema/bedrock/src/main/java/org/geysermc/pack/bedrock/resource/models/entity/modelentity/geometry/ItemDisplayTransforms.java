package org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry;

import com.google.gson.annotations.SerializedName;

public class ItemDisplayTransforms {
  public float[] rotation;

  public float[] scale;

  public float[] translation;

  @SerializedName("scale_pivot")
  public float[] scalePivot;

  @SerializedName("rotation_pivot")
  public float[] rotationPivot;

  /**
   * Amount in degrees the block should be rotated on each axis. "rotation" is specified as [x, y, z] using floating point values and must be axis aligned, otherwise the value will be rounded to the nearest axis-aligned value.
   *
   * @return Rotation
   */
  public float[] rotation() {
    return this.rotation;
  }

  /**
   * Amount in degrees the block should be rotated on each axis. "rotation" is specified as [x, y, z] using floating point values and must be axis aligned, otherwise the value will be rounded to the nearest axis-aligned value.
   *
   * @param rotation Rotation
   */
  public void rotation(float[] rotation) {
    this.rotation = rotation;
  }

  /**
   * Amount the block should be scaled along each axis. "scale" is specified as [x, y, z] using floating point values.
   *
   * @return Scale
   */
  public float[] scale() {
    return this.scale;
  }

  /**
   * Amount the block should be scaled along each axis. "scale" is specified as [x, y, z] using floating point values.
   *
   * @param scale Scale
   */
  public void scale(float[] scale) {
    this.scale = scale;
  }

  /**
   * Amount the block should be translated along each axis. "translation" is specified as [x, y, z] using floating point values.
   *
   * @return Translation
   */
  public float[] translation() {
    return this.translation;
  }

  /**
   * Amount the block should be translated along each axis. "translation" is specified as [x, y, z] using floating point values.
   *
   * @param translation Translation
   */
  public void translation(float[] translation) {
    this.translation = translation;
  }

  /**
   * Offset to the pivot point around which to apply the scale. "scale_pivot" is specified as [x, y, z] using floating point values.
   *
   * @return Scale Pivot
   */
  public float[] scalePivot() {
    return this.scalePivot;
  }

  /**
   * Offset to the pivot point around which to apply the scale. "scale_pivot" is specified as [x, y, z] using floating point values.
   *
   * @param scalePivot Scale Pivot
   */
  public void scalePivot(float[] scalePivot) {
    this.scalePivot = scalePivot;
  }

  /**
   * Offset to the pivot point around which to apply the rotation. "rotation_pivot" is specified as [x, y, z] using floating point values.
   *
   * @return Rotation Pivot
   */
  public float[] rotationPivot() {
    return this.rotationPivot;
  }

  /**
   * Offset to the pivot point around which to apply the rotation. "rotation_pivot" is specified as [x, y, z] using floating point values.
   *
   * @param rotationPivot Rotation Pivot
   */
  public void rotationPivot(float[] rotationPivot) {
    this.rotationPivot = rotationPivot;
  }
}
