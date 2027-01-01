// The parts catalog. Order inside each list is fixed because saves store positions; the shop sorts by price.
// $ = price, up = what it helps, down = what it strains. Everything else feeds the physics in sim.js.
const PARTS = (() => {
  const o = (n, $, up, down, x = {}) => ({ n, $, up, down, ...x });
  return {
    pistons: { name: 'Pistons', opts: [
      o('Cast 9.5:1', 0, 'Fine for a stock engine', 'brittle under knock', { cr: 9.5, tq: 400, brittle: 1.6 }),
      o('Forged dish 8.5:1', 850, 'Lots of room for boost before knock', 'lazy off boost', { cr: 8.5, tq: 900 }),
      o('Forged dome 11.5:1', 950, 'More torque everywhere without boost', 'knocks early on pump fuel', { cr: 11.5, tq: 800 }),
      o('Hypereutectic 10:1', 320, 'A cheap step up in torque', 'still brittle under knock', { cr: 10, tq: 470, brittle: 1.3 }),
      o('Forged flat-top 9:1', 1100, 'Boost friendly and awake off boost', 'a compromise at both ends', { cr: 9, tq: 1000 }),
      o('Race dome 12.8:1', 1400, 'The most torque an NA engine can make', 'needs race fuel or E85', { cr: 12.8, tq: 850 }) ] },
    rods: { name: 'Connecting rods', opts: [
      o('Tired cast rods', 0, 'Already in there', 'weakest link once boosted', { tq: 345, rpm: 7100 }),
      o('Forged H-beam', 780, 'Holds serious torque', 'slightly heavier', { tq: 620, rpm: 8300 }),
      o('Billet', 1900, 'Very hard to break', 'heaviest option', { tq: 1000, rpm: 9200 }),
      o('Shot-peened stock, new bolts', 260, 'A cheap safety margin', 'still cast', { tq: 430, rpm: 7600 }),
      o('Titanium', 3400, 'Light enough for huge revs', 'painful price', { tq: 880, rpm: 10200, j: -0.02 }) ] },
    crank: { name: 'Crankshaft', opts: [
      o('Stock cast 2.4', 0, 'Known quantity', 'shakes at high rpm', { d: 1, tq: 520, rpm: 7900 }),
      o('Balanced and knife-edged', 450, 'Revs faster and smoother', 'no extra torque', { d: 1, tq: 560, rpm: 8800, j: -0.03 }),
      o('Forged 2.6 stroker', 2200, 'More displacement, more torque everywhere', 'lower safe rpm', { d: 1.085, tq: 850, rpm: 8100 }),
      o('Billet 2.7 stroker', 4200, 'The biggest this block can be', 'needs air, fuel and clutch to match', { d: 1.135, tq: 1200, rpm: 8600 }) ] },
    oiling: { name: 'Oil system', opts: [
      o('Stock pan', 0, 'Simple', 'oil sloshes away from the pickup above 0.95 g', { g: 0.97 }),
      o('Baffled pan', 380, 'Keeps the pickup covered to about 1.2 g', 'slight weight', { g: 1.2, kg: 2 }),
      o('Dry sump', 2900, 'Never starves, and the engine sits lower', 'expensive plumbing', { g: 3, kg: 6, cg: -0.012 }) ] },
    gasket: { name: 'Head gasket', opts: [
      o('Old composite', 0, 'Seals a stock engine', 'lifts at about 9.5 psi', { psi: 9.5 }),
      o('Steel with head studs', 340, 'Seals serious boost', 'stress moves to the rods', { psi: 28 }),
      o('O-ringed block', 980, 'Seals anything', 'machine work', { psi: 50 }),
      o('Multi-layer steel', 160, 'Good to about 16 psi', 'stock bolts stretch', { psi: 16 }) ] },
    cams: { name: 'Camshafts', opts: [
      o('Stock 232°', 0, 'Strong low end, smooth idle', 'runs out of breath up top', { pk: 4100, w: 3000, vm: 0, lift: 13 }),
      o('Street 256°', 420, 'Wider power band', 'softer below 3,000 rpm', { pk: 4800, w: 3050, vm: 0.03, lift: 15.5 }),
      o('Race 272°', 780, 'Pulls hard to redline', 'needs valve springs and revs', { pk: 5800, w: 3100, vm: 0.06, lift: 18 }),
      o('Drag 288°', 1100, 'Huge top end', 'barely idles, dead down low', { pk: 6700, w: 3100, vm: 0.08, lift: 20 }),
      o('Turbo grind 260°', 900, 'Low overlap keeps boost in the cylinder', 'ordinary without boost', { pk: 5300, w: 3150, vm: 0.015, boostVm: 0.07, lift: 17 }) ] },
    camgears: { name: 'Cam gears', opts: [
      o('Fixed', 0, 'Nothing to get wrong', 'cam timing is locked', {}),
      o('Adjustable', 240, 'Unlocks cam timing on the dyno', 'easy to lose power with', { adj: 1 }) ] },
    springs: { name: 'Valve springs', opts: [
      o('Stock', 0, 'Low friction', 'valves float near 6,800 rpm', { flo: 6750 }),
      o('Stiff singles', 220, 'Safe to about 7,900 rpm', 'slightly more drag', { flo: 7900, fr: 0.03 }),
      o('Dual titanium', 780, 'Safe to about 9,200 rpm', 'more valvetrain drag', { flo: 9200, fr: 0.06 }),
      o('Beehive', 480, 'Safe to about 8,500 rpm with little drag', 'limited boost headroom', { flo: 8500, fr: 0.02 }) ] },
    head: { name: 'Cylinder head', opts: [
      o('Stock ports', 0, 'Good port speed', 'limits airflow', { vm: 0 }),
      o('Ported and polished', 900, 'Breathes better everywhere', 'more air needs more fuel', { vm: 0.065 }),
      o('CNC head, big valves', 2600, 'The best airflow on sale', 'wants cams and revs to use it', { vm: 0.12, pk: 200 }) ] },
    induction: { name: 'Turbo or intake', opts: [
      o('Stock airbox', 0, 'Instant response', 'no boost', {}),
      o('Cold air intake', 180, 'Cooler, freer breathing', 'modest gain', { vm: 0.035 }),
      o('Small turbo', 900, 'Boost from 2,500 rpm', 'chokes at high rpm', { turbo: 1, sz: 40, spool: 2500, tau: 0.3, cap: 205 }),
      o('Medium turbo', 2100, 'Strong middle and top', 'noticeable lag', { turbo: 2, sz: 52, spool: 3350, tau: 0.6, cap: 320 }),
      o('Big turbo', 3600, 'Massive top end', 'asleep below 4,500 rpm', { turbo: 3, sz: 64, spool: 4500, tau: 1.15, cap: 540 }),
      o('Individual throttle bodies', 1900, 'The sharpest NA breathing there is', 'no boost, ever', { vm: 0.095, itb: 1 }),
      o('Medium ball-bearing turbo', 4200, 'Medium power with small-turbo response', 'costs twice as much', { turbo: 2, sz: 54, spool: 2850, tau: 0.34, cap: 345, bb: 1 }),
      o('Large ball-bearing turbo', 6200, 'Big power that arrives early', 'everything else must keep up', { turbo: 3, sz: 64, spool: 3750, tau: 0.6, cap: 560, bb: 1 }),
      o('Twin-scroll monster', 8500, 'The reason the neighbors moved', 'will find every weak part', { turbo: 3, sz: 74, spool: 4100, tau: 0.75, cap: 760, bb: 1 }),
      o('Supercharger', 2900, 'Boost rises with rpm and has no lag', 'the belt steals power', { sup: 1, tau: 0.02, cap: 330, kg: 16 }) ] },
    manifold: { name: 'Intake manifold', opts: [
      o('Stock', 0, 'Balanced', 'restrictive up top', {}),
      o('Short runner', 350, 'Moves power up the range', 'weaker low end', { vm: 0.02, pk: 450 }),
      o('Long runner', 300, 'Fattens the middle', 'gives up top end', { vm: 0.025, pk: -450 }),
      o('Billet plenum', 1300, 'Even flow to every cylinder', 'pricey for the gain', { vm: 0.05, pk: 250 }) ] },
    throttle: { name: 'Throttle body', opts: [
      o('60 mm stock', 0, 'Smooth', 'chokes past about 200 whp', { cap: 250 }),
      o('70 mm', 260, 'Opens up the top end', 'touchy at low speed', { cap: 430 }),
      o('80 mm', 520, 'Never a restriction', 'very touchy', { cap: 900 }) ] },
    wastegate: { name: 'Boost control', opts: [
      o('Stock actuator', 0, 'Safe', 'boost is fixed at 7 psi', { max: 7 }),
      o('Manual controller', 140, 'Up to 17 psi', 'crude', { max: 17 }),
      o('External gate, electronic', 680, 'Up to 34 psi, and spools sooner', 'enough rope to hang yourself', { max: 34, spool: -150, e: 1 }) ] },
    intercooler: { name: 'Intercooler', opts: [
      o('None', 0, 'No extra lag', 'hot air invites knock', { eff: 0 }),
      o('Front mount', 480, 'Cooler, denser air', 'slight lag', { eff: 0.7, lag: 0.05, kg: 8 }),
      o('Oversized core', 900, 'Shrugs off heat', 'more volume to fill', { eff: 0.84, lag: 0.16, kg: 14 }),
      o('Air to water', 1600, 'The coldest charge, short pipes', 'heaviest option', { eff: 0.92, lag: 0.03, kg: 19 }) ] },
    exman: { name: 'Exhaust manifold', opts: [
      o('Cast log', 0, 'Never cracks', 'cylinders fight each other', {}),
      o('Tubular header', 420, 'Better flow and quicker spool', 'runs hot', { vm: 0.02, spool: -150 }),
      o('Equal-length race header', 1150, 'Best flow, quickest spool, best noise', 'expensive welding', { vm: 0.045, spool: -350 }) ] },
    exhaust: { name: 'Exhaust', opts: [
      o('Rusty stock', 0, 'Quiet', 'chokes above stock power', { cap: 165 }),
      o('2.5 inch cat-back', 320, 'Frees the middle', 'louder', { cap: 280, spool: -100 }),
      o('3 inch straight', 640, 'Turbo spools sooner', 'loses a little NA torque', { cap: 520, spool: -250, low: 0.02 }),
      o('3.5 inch titanium', 1900, 'Flows everything and saves weight', 'the police know you by name', { cap: 820, spool: -300, low: 0.025, kg: -9 }) ] },
    nitrous: { name: 'Nitrous', opts: [
      o('None', 0, 'Nothing to refill', 'no panic button', {}),
      o('50 shot', 550, 'Press it mid-race for 50 hp', 'raises knock and heat', { nos: 50, secs: 6, kg: 9 }),
      o('100 shot', 900, 'A real shove for 6 seconds', 'needs strong rods', { nos: 100, secs: 6, kg: 10 }),
      o('200 shot', 1700, 'Rearranges the scenery', 'breaks stock engines instantly', { nos: 200, secs: 6, kg: 14 }) ] },
    injectors: { name: 'Injectors', opts: [
      o('270 cc', 0, 'Fine for stock power', 'runs lean with boost', { cc: 270 }),
      o('550 cc', 260, 'Feeds a street turbo', 'short of fuel on E85', { cc: 550 }),
      o('1,000 cc', 620, 'Feeds a big turbo', 'rougher idle', { cc: 1000 }),
      o('750 cc', 420, 'Headroom for a healthy street build', 'E85 eats the headroom', { cc: 750 }),
      o('1,650 cc', 1150, 'Feeds anything, on any fuel', 'needs a pump to match', { cc: 1650 }) ] },
    pump: { name: 'Fuel pump', opts: [
      o('Stock', 0, 'Quiet', 'gives up near 230 hp', { gs: 18 }),
      o('255 L/h', 160, 'Good to about 450 hp on gasoline', 'E85 needs more', { gs: 37 }),
      o('340 L/h', 320, 'Good to about 600 hp on gasoline', 'noisy', { gs: 52 }),
      o('Twin pumps and surge tank', 780, 'More fuel than you can burn', 'smells like a race car', { gs: 115, kg: 7 }) ] },
    fuel: { name: 'Fuel', opts: [
      o('91 pump', 0, 'Easy to find', 'knocks first', { oct: 6, st: 14.7, rho: 0.74 }),
      o('100 race', 350, 'More timing and boost', 'smells expensive, is', { oct: 11, st: 14.7, rho: 0.74 }),
      o('E85 conversion', 450, 'Excellent knock resistance', 'needs about 45% more fuel flow', { oct: 17, st: 9.8, rho: 0.78, pow: 0.03 }),
      o('93 pump', 60, 'A bit more margin', 'only a bit', { oct: 7.5, st: 14.7, rho: 0.74 }) ] },
    ignition: { name: 'Ignition', opts: [
      o('Worn plugs and cap', 0, 'It mostly works', 'misses at high rpm', { kv: 0.83 }),
      o('Cold plugs, coil packs', 240, 'Clean spark on moderate boost', 'can blow out at high boost', { kv: 1.95 }),
      o('CDI system', 620, 'Lights any mixture', 'overkill on a stock engine', { kv: 4.5 }),
      o('Fresh plugs and cap', 45, 'All four cylinders, every time', 'blows out under boost', { kv: 1.5 }) ] },
    ecu: { name: 'Engine computer', opts: [
      o('Stock ECU', 0, 'Safe map', 'fuel, timing and rev limit are all locked', { rpm: 6500, ign: 0, afr: [12.8, 12.8] }),
      o('Piggyback', 380, 'Unlocks fuel, timing and up to 7,400 rpm', 'one setting for the whole range', { rpm: 7400, ign: 6, afr: [11.4, 13.8] }),
      o('Standalone', 1500, 'Full control, with separate mid and top maps', 'will let you do anything, including stupid things', { rpm: 10000, ign: 14, afr: [10.5, 14.7], zones: 1 }),
      o('Standalone with knock control', 3200, 'Pulls timing by itself when it hears knock', 'hides problems until it cannot', { rpm: 10000, ign: 14, afr: [10.5, 14.7], zones: 1, kc: 1 }) ] },
    cooling: { name: 'Radiator', opts: [
      o('Tired radiator', 0, 'No extra weight', 'heat builds on long pulls', { cool: 1 }),
      o('Aluminum radiator', 280, 'Steady on track', 'slight weight', { cool: 1.9, kg: 4 }),
      o('Radiator and oil cooler', 560, 'Survives big power', 'nose weight', { cool: 3, kg: 11 }),
      o('Ducted race package', 1200, 'Flat temperatures all day', 'a little more drag', { cool: 4.6, kg: 13, cd: 0.015 }) ] },
    clutch: { name: 'Clutch', opts: [
      o('Glazed stock', 0, 'Easy to drive', 'slips past 265 Nm', { cap: 265, sh: 0.42 }),
      o('Stage 2', 420, 'Grips a street turbo', 'heavier pedal', { cap: 460, sh: 0.32 }),
      o('Twin disc', 1100, 'Holds big power, fast shifts', 'harsh', { cap: 850, sh: 0.24 }),
      o('Triple disc', 2200, 'Holds everything', 'on or off, nothing between', { cap: 1400, sh: 0.22 }) ] },
    flywheel: { name: 'Flywheel', opts: [
      o('Stock 9 kg', 0, 'Stores energy for launches', 'revs slowly', { j: 0 }),
      o('Chromoly 5 kg', 290, 'Revs and shifts faster', 'easier to bog at launch', { j: -0.035, sh: 0.92, bog: 0.03 }),
      o('Aluminum 3 kg', 620, 'Snaps up through the gears', 'bogs without revs at launch', { j: -0.05, sh: 0.86, bog: 0.06 }) ] },
    gearbox: { name: 'Gearbox', opts: [
      o('Worn 5-speed', 0, 'It has gears', 'ratios locked, crunches past 380 Nm', { cap: 380, sh: 1, eff: 0.965 }),
      o('Rebuilt, choice of final drive', 350, 'Unlocks the final drive', 'gears still locked', { cap: 460, sh: 0.92, fd: 1, eff: 0.972 }),
      o('Close-ratio dog box', 2400, 'Unlocks every ratio, much faster shifts', 'whines constantly', { cap: 800, sh: 0.55, fd: 1, all: 1, eff: 0.98 }),
      o('Sequential', 6500, 'Shifts in a blink', 'sounds like a dentist', { cap: 1500, sh: 0.22, fd: 1, all: 1, eff: 0.982 }) ] },
    shaft: { name: 'Driveshaft', opts: [
      o('Two-piece steel', 0, 'Quiet and cheap', 'heavy, with a worn center bearing', { eff: 0.985, cap: 900 }),
      o('One-piece aluminum', 340, 'Lighter, with one less joint to lose power in', 'more vibration', { eff: 0.99, cap: 1400, kg: -5, j: -0.004 }),
      o('Carbon fiber', 1150, 'Almost no weight to spin up', 'hates being scraped on speed bumps', { eff: 0.993, cap: 2300, kg: -9, j: -0.007 }) ] },
    axles: { name: 'Axles', opts: [
      o('Tired stock', 0, 'They still turn', 'torn boots, dry joints, and weak on sticky tires', { eff: 0.982, cap: 2900 }),
      o('Fresh joints and bearings', 160, 'Rolls freely again', 'no stronger than stock', { eff: 0.987, cap: 3100 }),
      o('Chromoly axles', 780, 'Survives hard launches', 'slightly heavier', { eff: 0.988, cap: 4700, kg: 2 }),
      o('Race axles, low-drag bearings', 1900, 'Strongest, and wastes the least', 'needs regular service', { eff: 0.992, cap: 7500, kg: -2, j: -0.002 }) ] },
    diff: { name: 'Differential', opts: [
      o('Open', 0, 'Turns in easily', 'spins the inside tire', { lsd: 0.8, eff: 0.965 }),
      o('1.5-way limited slip', 900, 'Both tires drive', 'pushes slightly on entry', { lsd: 1, bal: 0.012, eff: 0.962 }),
      o('Welded', 90, 'Both tires drive, for the price of lunch', 'pushes badly in corners', { lsd: 0.98, bal: 0.07, eff: 0.966 }),
      o('Active', 1900, 'Full drive with no push', 'price', { lsd: 1.03, eff: 0.966 }),
      o('Helical, polished gears', 1300, 'Less friction, and no push', 'less bite than plates on a hard launch', { lsd: 0.96, eff: 0.977 }) ] },
    tires: { name: 'Tires', opts: [
      o('Bargain all-seasons', 0, 'They are round', 'very little grip', { mu: 0.92, opt: -0.6 }),
      o('Summer performance', 560, 'Strong street grip', 'wants real camber', { mu: 1.09, opt: -1 }),
      o('Semi-slicks', 980, 'Track grip', 'more roll, fussy alignment', { mu: 1.3, opt: -1.6 }),
      o('Drag radials', 720, 'Huge launch traction', 'vague in corners', { mu: 1.04, opt: -0.5, lng: 1.38 }),
      o('Full slicks', 1900, 'The most grip you can buy', 'needs oil control and stiff springs', { mu: 1.47, opt: -2 }),
      o('Used summer tires', 220, 'Real rubber, second hand', 'two different brands', { mu: 1.0, opt: -0.8 }) ] },
    dampers: { name: 'Springs and dampers', opts: [
      o('Worn stock struts', 0, 'Soft on potholes', 'floaty, and nothing on them adjusts', { lim: { sF: 22, sR: 24, hF: 0, hR: 0, d: [30, 30] } }),
      o('Adjustable coilovers', 1200, 'Unlocks spring rate, ride height and damping', 'easy to set up badly', { kg: -6 }),
      o('Lowering springs, sport dampers', 420, 'Lower and firmer, with a damping knob', 'spring rate and height are fixed', { lim: { sF: 38, sR: 42, hF: -28, hR: -24, d: [30, 65] } }),
      o('3-way race dampers', 3600, 'The tire never leaves the road', 'will expose bad settings', { kg: -8, rough: 1.035 }) ] },
    bars: { name: 'Sway bars', opts: [
      o('Stock bars', 0, 'Comfortable', 'nothing to adjust', {}),
      o('Adjustable rear bar', 190, 'Unlocks the rear bar, to dial out the push', 'front stays stock', { r: 1 }),
      o('Adjustable front and rear', 420, 'Unlocks both bars', 'slight weight', { r: 1, f: 1, kg: 3 }),
      o('Hollow race bars', 980, 'Unlocks both bars, and saves weight', 'clunks over every driveway', { r: 1, f: 1, kg: -4 }) ] },
    arms: { name: 'Alignment parts', opts: [
      o('Stock arms', 0, 'Toe can be set at any alignment shop', 'camber and caster are fixed', {}),
      o('Camber bolts', 70, 'Unlocks camber down to about −2°', 'caster stays fixed', { cam: [-2, 0] }),
      o('Adjustable arms and top mounts', 560, 'Unlocks full camber and caster', 'more road noise', { cam: [-5, 1], cas: 1 }),
      o('Race arms, solid joints', 1450, 'Full adjustment and less weight', 'you will feel painted lines', { cam: [-5, 1], cas: 1, kg: -6 }) ] },
    brakes: { name: 'Brakes', opts: [
      o('Stock', 0, 'Light', 'fade over a lap', { g: 0.86, fade: 1 }),
      o('Big brake kit', 1500, 'Later braking, no fade', 'unsprung weight', { g: 1.3, fade: 0.15, kg: 7 }),
      o('Track pads and fluid', 180, 'Bite harder, fade less', 'squeal at every stop sign', { g: 1.0, fade: 0.5 }),
      o('Carbon race brakes', 4200, 'Stop the planet', 'cost as much as the car did', { g: 1.7, fade: 0, kg: -9 }) ] },
    weight: { name: 'Weight reduction', opts: [
      o('Full interior', 0, 'Cup holders', '95 kg of them', {}),
      o('Rear seats and carpet out', 40, 'Free speed', 'no more friends in the back', { kg: -32 }),
      o('Gutted with cage', 750, 'Much lighter and stiffer', 'no radio', { kg: -64, stiff: 1.01 }),
      o('Carbon panels', 3800, 'Light enough to feel in every corner', 'do not lean on it', { kg: -128, stiff: 1.01 }) ] },
    aero: { name: 'Aero', opts: [
      o('None', 0, 'Least drag', 'floats at speed', {}),
      o('Lip and trunk wing', 350, 'Some grip in fast corners', 'a little drag', { df: 0.35, cd: 0.03, kg: 4 }),
      o('Splitter and GT wing', 1600, 'Serious grip in fast corners', 'slower on long straights', { df: 1.0, cd: 0.1, kg: 11 }) ] }
  };
})();
if (typeof module !== 'undefined') module.exports = PARTS;
