package com.sxilverr.lootall.network;

import com.sxilverr.lootall.LootAll;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

public class LootHistoryMessage implements IMessage {
    public boolean first;
    public boolean auto;
    public ITextComponent transfer;
    public ITextComponent name;
    public BlockPos pos;
    public List<ItemStack> items = new ArrayList<ItemStack>();

    public LootHistoryMessage() {
    }

    public LootHistoryMessage(ITextComponent name, BlockPos pos, List<ItemStack> items) {
        this.name = name;
        this.pos = pos;
        this.items = items;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        first = buf.readBoolean();
        auto = buf.readBoolean();
        transfer = buf.readBoolean() ? readText(buf) : null;
        name = readText(buf);
        pos = BlockPos.fromLong(buf.readLong());
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            items.add(ByteBufUtils.readItemStack(buf));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(first);
        buf.writeBoolean(auto);
        buf.writeBoolean(transfer != null);
        if (transfer != null) {
            writeText(buf, transfer);
        }
        writeText(buf, name);
        buf.writeLong(pos.toLong());
        buf.writeInt(items.size());
        for (ItemStack stack : items) {
            ByteBufUtils.writeItemStack(buf, stack);
        }
    }

    private static ITextComponent readText(ByteBuf buf) {
        return ITextComponent.Serializer.jsonToComponent(ByteBufUtils.readUTF8String(buf));
    }

    private static void writeText(ByteBuf buf, ITextComponent text) {
        ByteBufUtils.writeUTF8String(buf, ITextComponent.Serializer.componentToJson(text));
    }

    public static class Handler implements IMessageHandler<LootHistoryMessage, IMessage> {
        @Override
        public IMessage onMessage(LootHistoryMessage message, MessageContext ctx) {
            LootAll.proxy.addHistory(message);
            return null;
        }
    }
}
