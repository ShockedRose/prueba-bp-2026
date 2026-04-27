import { matchesSearch } from "./crud-utils";
describe("matchesSearch", () => {
  it("finds a row by any visible value", () => {
    expect(
      matchesSearch({ nombre: "Jose Lema", telefono: "098254785" }, "lema"),
    ).toBe(true);
    expect(
      matchesSearch({ nombre: "Jose Lema", telefono: "098254785" }, "000"),
    ).toBe(false);
  });
});
