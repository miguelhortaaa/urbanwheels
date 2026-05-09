import mongoose from 'mongoose';

const clienteSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  nome: { type: String, required: true },
  email: { type: String, required: true, unique: true },
  subscricao: { type: String, enum: ['OCASIONAL', 'ANUAL'], required: true },
});

export const Cliente = mongoose.model('Cliente', clienteSchema);
