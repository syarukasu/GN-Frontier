// GN-114: Replace overlapping upstream recipes with reversible conversions for saved GN parts.
ServerEvents.recipes(event => {
  if (!Platform.isLoaded("miningfarms")) return;

  const hardware = {
    cpu_pentium_g4560: "pentium_g4560",
    cpu_i3_6100: "core_i3_6100",
    cpu_i5_2500k: "core_i5_2500k",
    gpu_8800_gtx: "geforce_8800_gtx",
    gpu_gtx_480: "gtx_480"
  };

  // Keep the GN Frontier part progression and let either item work with older saves and orders.
  Object.keys(hardware).forEach(legacy => {
    const upstream = "miningfarms:" + hardware[legacy];
    const part = "gnfrontier:" + legacy;
    event.remove({ id: upstream });
    event.shapeless(upstream, [part]).id("gnfrontier:mining_hardware/to_mining_farms/" + legacy);
    event.shapeless(part, [upstream]).id("gnfrontier:mining_hardware/to_frontier/" + legacy);
  });
});
