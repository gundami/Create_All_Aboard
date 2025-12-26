package steve_gall.create_all_aboard.common.content.train;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import steve_gall.create_all_aboard.common.config.CreateTrainwreckedConfig;

public class ElectricityStorage
{
	private int stored;
	private int capacity;

	public ElectricityStorage()
	{
		// 默认容量为0，在列车组装时根据引擎类型设置
		this.capacity = 0;
		this.stored = 0;
	}

	public ElectricityStorage(CompoundTag tag)
	{
		this();
		this.readNbt(tag);
	}

	public ElectricityStorage(FriendlyByteBuf buffer)
	{
		this();
		this.readNetwork(buffer);
	}

	/**
	 * Consume electricity from storage
	 * @param amount Amount to consume (in FE)
	 * @param simulate If true, only simulate the consumption
	 * @return Actual amount consumed
	 */
	public int consume(int amount, boolean simulate)
	{
		int consumed = Math.min(amount, this.stored);

		if (!simulate)
		{
			this.stored -= consumed;
		}

		return consumed;
	}

	/**
	 * Add electricity to storage
	 * @param amount Amount to add (in FE)
	 * @param simulate If true, only simulate the addition
	 * @return Actual amount added
	 */
	public int charge(int amount, boolean simulate)
	{
		int toAdd = Math.min(amount, this.capacity - this.stored);

		if (!simulate)
		{
			this.stored += toAdd;
		}

		return toAdd;
	}

	public int getStored()
	{
		return this.stored;
	}

	public void setStored(int stored)
	{
		this.stored = Math.max(0, Math.min(stored, this.capacity));
	}

	public int getCapacity()
	{
		return this.capacity;
	}

	public void setCapacity(int capacity)
	{
		this.capacity = Math.max(0, capacity);
		this.stored = Math.min(this.stored, this.capacity);
	}

	public double getStoredPercentage()
	{
		return this.capacity > 0 ? (double) this.stored / this.capacity : 0.0D;
	}

	public boolean isEmpty()
	{
		return this.stored <= 0;
	}

	public boolean isFull()
	{
		return this.stored >= this.capacity;
	}

	public void readNbt(CompoundTag tag)
	{
		this.stored = tag.getInt("stored");
		this.capacity = tag.getInt("capacity");
	}

	public CompoundTag writeNbt()
	{
		CompoundTag tag = new CompoundTag();
		tag.putInt("stored", this.stored);
		tag.putInt("capacity", this.capacity);
		return tag;
	}

	public void readNetwork(FriendlyByteBuf buffer)
	{
		this.stored = buffer.readInt();
		this.capacity = buffer.readInt();
	}

	public void writeNetwork(FriendlyByteBuf buffer)
	{
		buffer.writeInt(this.stored);
		buffer.writeInt(this.capacity);
	}
}
