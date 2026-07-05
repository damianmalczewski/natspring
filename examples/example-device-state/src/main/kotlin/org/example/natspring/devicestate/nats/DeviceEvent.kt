package org.example.natspring.devicestate.nats

data class DeviceEvent(
    val deviceId: String,
    val propertyName: String,
    val propertyValue: Double?,
    val propertyValueString: String?,
    val propertyValueBoolean: Boolean?,
    val propertyValueData: ByteArray?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DeviceEvent) return false
        return deviceId == other.deviceId &&
            propertyName == other.propertyName &&
            propertyValue == other.propertyValue &&
            propertyValueString == other.propertyValueString &&
            propertyValueBoolean == other.propertyValueBoolean &&
            propertyValueData.contentEquals(other.propertyValueData)
    }

    override fun hashCode(): Int {
        var result = deviceId.hashCode()
        result = 31 * result + propertyName.hashCode()
        result = 31 * result + (propertyValue?.hashCode() ?: 0)
        result = 31 * result + (propertyValueString?.hashCode() ?: 0)
        result = 31 * result + (propertyValueBoolean?.hashCode() ?: 0)
        result = 31 * result + (propertyValueData?.contentHashCode() ?: 0)
        return result
    }
}

private fun ByteArray?.contentEquals(other: ByteArray?): Boolean =
    if (this == null) other == null else other != null && this.contentEquals(other)
