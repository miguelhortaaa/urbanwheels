import { Counter } from '../models/Counter.js';

export async function getNextSequence(name) {
  const doc = await Counter.findByIdAndUpdate(
    name,
    { $inc: { seq: 1 } },
    { new: true, upsert: true }
  );
  return doc.seq;
}

export async function setSequenceFloor(name, minValue) {
  await Counter.findByIdAndUpdate(
    name,
    { $max: { seq: minValue } },
    { upsert: true }
  );
}
